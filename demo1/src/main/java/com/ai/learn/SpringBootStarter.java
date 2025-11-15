package com.ai.learn;

import ch.qos.logback.core.util.StringUtil;
import com.ai.learn.advisor.LegalVerification;
import com.ai.learn.client.Tasks;
import com.ai.learn.tool.MarkdownFileWriter;
import jdk.swing.interop.SwingInterOpUtils;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.PromptChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.ai.deepseek.DeepSeekChatOptions;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.reader.markdown.config.MarkdownDocumentReaderConfig;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.Resource;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * ClassName: SpringBootStarter
 * Package: com.ai.learn
 */
@SpringBootApplication
public class SpringBootStarter {
    public static void main(String[] args) {
        SpringApplication.run(SpringBootStarter.class, args);
    }

    @Bean
    @Order(1)
    public CommandLineRunner RagPrepare(@Value("classpath:file/01_第一章 概述.md") Resource resource, @Autowired VectorStore vectorStore){
        return args -> {
            // 文档读取
            MarkdownDocumentReaderConfig config = MarkdownDocumentReaderConfig.builder()
                    .withHorizontalRuleCreateDocument(true)     // 分割线创建新document
                    .withIncludeCodeBlock(false)                // 代码创建新document
                    .withIncludeBlockquote(false)               // 引用创建新document
                    .withAdditionalMetadata("filename", resource.getFilename())    // 每个document添加的元数据
                    .build();
            MarkdownDocumentReader markdownDocumentReader = new MarkdownDocumentReader(resource, config);
            List<Document> documents = markdownDocumentReader.read();


            /**
             * 文档分割：
             *1. chunkSize (默认值: 800)      100
             *   ○ 每个文本块的目标大小，以token为单位
             *2. minChunkSizeChars (默认值: 350)     建议小一点
             *   ○ 如果块超过最小块字符数( 按照块的最后. ! ? \n  符号截取)
             *   ○ 如果块没超过最小块字符数，  不会按照符号截取(保留原块）。
             *3. minChunkLengthToEmbed (默认值: 5)  5
             *   ○ 丢弃短于此长度的文本块(如果去掉\r\n， 只剩5个有效文本， 那就丢掉）
             *4. maxNumChunks (默认值: 10000)
             *   ○ 最多能分多少个块， 超过了就不管了
             *5. keepSeparator (默认值: true)
             *   ○ 是否在块中保留分隔符、换行符 \r\n
             */
            TokenTextSplitter splitter = new TokenTextSplitter(100, 400, 10, 5000, true);
            List<Document> apply = splitter.apply(documents);
            // 文档存储
            vectorStore.add(apply);
            apply.forEach(System.out::println);
        };
    }


    @Bean
    @Order(2)
    public CommandLineRunner predefineQuestions(@Autowired ChatClient taskDivideClient, @Autowired ChatClient reviewClient, @Autowired ChatClient userQueryClient, @Autowired ChatClient chatClient, @Autowired VectorStore vectorStore) {
        return args -> {
            Scanner scanner = new Scanner(System.in);
            do {
                System.out.println("请输入：");
                String userPrompt = scanner.nextLine();
                if ("exit".equals(userPrompt)) {
                    break;
                }

                Tasks task = taskDivideClient
                        .prompt()
                        .user(userPrompt)
                        .advisors(p -> p.param(ChatMemory.CONVERSATION_ID,"1"))
                        .call()
                        .entity(Tasks.class);
                Tasks.Task taskType = task.getTask();
                System.out.println("***********************************************************************");
                switch (taskType) {
                    case  REVIEW -> {
                        System.out.println(taskType);
                        Map systemParams = Map.of("role","java开发工程师","skill","精通java开发所有语法，熟练使用github mcp工具","step","1、使用github mcp工具查询用户Mq-Lv的所有项目信息；2、根据用户提示词中的信息名称，查询对应的项目信息；3、获取项目中用户所提到的分支代码；4、与master分支代码对比；5、分析出用户所提到的分支相较于master分支的改动点；6、分析改动点并对代码质量进行评审；7、使用将字符串内容保存为本地Markdown文件的工具将输出保存为本地markdowm文件，文件名为分支+随机数","restrictive","仅需输出需要修改的代码以及修改建议");
                        String project = task.getProject();
                        String branch = task.getBranch();
                        if (StringUtil.isNullOrEmpty(project) || StringUtil.isNullOrEmpty(branch)) {
                            System.out.println("请输入项目名称：");
                            project = scanner.nextLine();
                            System.out.println("请输入分支名称：");
                            branch = scanner.nextLine();
                        }
                        Map userParams = Map.of("project",project,"branch",branch);
                        Flux<String> content = reviewClient
                                .prompt()
                                .user(p -> p.params(userParams))
                                .system(p -> p.params(systemParams))
                                .advisors(p -> p.param(ChatMemory.CONVERSATION_ID,"1"))
                                .stream()
                                .content();
                        System.out.println("-------------------------------------------------------------最终输出-----------------------------------------------------------");
                        content.toIterable().forEach(System.out::print);
                    }
                    case QUERY -> {
                        System.out.println(taskType);
                        Flux<String> content = userQueryClient
                                .prompt()
                                .user(userPrompt)
                                .advisors(p -> p.param(ChatMemory.CONVERSATION_ID,"1"))
                                .stream()
                                .content();
                        System.out.println("-------------------------------------------------------------最终输出-----------------------------------------------------------");
                        content.toIterable().forEach(System.out::print);
                    }
                    case OTHER -> {
                        System.out.println(taskType);
                        Flux<String> content = chatClient
                                .prompt()
                                .user(userPrompt)
                                .advisors(p -> p.param(ChatMemory.CONVERSATION_ID,"1"))
                                .advisors(QuestionAnswerAdvisor.builder(vectorStore)
                                        .searchRequest(
                                                SearchRequest
                                                        .builder().query(userPrompt)
                                                        .topK(5)
                                                        .similarityThreshold(0.3)
                                                        .build())
                                        .build())
                                .stream()
                                .content();
                        System.out.println("-------------------------------------------------------------最终输出-----------------------------------------------------------");
                        content.toIterable().forEach(System.out::print);
                    }
                }
            } while (true);
        };
    }


//    @Bean
//    public CommandLineRunner predefineQuestions(MarkdownFileWriter tools, ChatMemory chatMemory, DeepSeekChatModel chatModel, ToolCallbackProvider mcpTools) {
//        return args -> {
//            DeepSeekChatOptions options = DeepSeekChatOptions.builder().model("deepseek-reasoner").temperature(1.0).maxTokens(65536).build();
//            /** chatClient构建*/
//            ChatClient.Builder builder = ChatClient.builder(chatModel)
//                    .defaultOptions(options)
//                    .defaultTools(tools)
//                    .defaultToolCallbacks(mcpTools)
//                    // 对话拦截：SimpleLoggerAdvisor日志打印、PromptChatMemoryAdvisor上下文记忆、输入参数校验
//                    .defaultAdvisors(new SimpleLoggerAdvisor(), PromptChatMemoryAdvisor.builder(chatMemory).build());
//            /** 系统与用户提示词模板 */
//            ChatClient chatClient = builder.build();
//
//            Scanner scanner = new Scanner(System.in);
//            do {
//                System.out.println("请输入：");
//                String userPrompt = scanner.nextLine();
//                if ("exit".equals(userPrompt)) {
//                    break;
//                }
//                String content = chatClient
//                                .prompt()
//                                .user(userPrompt)
//                                .advisors(p -> p.param(ChatMemory.CONVERSATION_ID,"1"))
//                                .call()
//                                .content();
//                        System.out.println("-------------------------------------------------------------最终输出-----------------------------------------------------------");
//                        System.out.println("输出：" + content);
//
//
//            } while (true);
//        };
//    }

//        @Bean
//    public CommandLineRunner predefineQuestions(MarkdownFileWriter tools, ChatMemory chatMemory, DeepSeekChatModel chatModel, ToolCallbackProvider mcpTools) {
//        return args -> {
//            DeepSeekChatOptions options = DeepSeekChatOptions.builder().model("deepseek-reasoner").temperature(1.0).maxTokens(65536).build();
//
//            ChatClient chatClient = ChatClient.builder(chatModel)
//                    .defaultOptions(options)
//                    .defaultSystem("""
//                            用户信息查询
//                            具体要求：根据用户提供的pin，使用工具查询用户信息
//                            输出限制：对于用户的个人敏感信息（包括但不限于姓名、手机号、身份证、地址）进行脱敏处理
//                            """)
//                    .defaultAdvisors(
//                            PromptChatMemoryAdvisor.builder(chatMemory).build(), new SimpleLoggerAdvisor()
//                    )
//                    .defaultTools(tools)
//                    .defaultToolCallbacks(mcpTools)
//                    .build();
//
//            Scanner scanner = new Scanner(System.in);
//            do {
//                System.out.println("请输入：");
//                String userPrompt = scanner.nextLine();
//                if ("exit".equals(userPrompt)) {
//                    break;
//                }
//                String content = chatClient
//                                .prompt()
//                                .user(userPrompt)
//                                .advisors(p -> p.param(ChatMemory.CONVERSATION_ID,"1"))
//                                .call()
//                                .content();
//                        System.out.println("-------------------------------------------------------------最终输出-----------------------------------------------------------");
//                        System.out.println("输出：" + content);
//
//
//            } while (true);
//        };
//    }
}

