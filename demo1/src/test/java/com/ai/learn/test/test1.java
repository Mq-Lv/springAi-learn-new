package com.ai.learn.test;

import com.ai.learn.advisor.LegalVerification;
import com.ai.learn.tool.NameCountsTools;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.PromptChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.ai.deepseek.DeepSeekChatOptions;
import org.springframework.ai.document.Document;
import org.springframework.ai.ollama.OllamaEmbeddingModel;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.reader.markdown.config.MarkdownDocumentReaderConfig;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.Resource;
import reactor.core.publisher.Flux;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * ClassName: test1
 * Package: com.ai.learn.test
 */
@SpringBootTest
public class test1 {
    @Autowired
    NameCountsTools tools;

    @Autowired
    ChatMemory chatMemory;

    private ChatClient chatClient;

    private ChatClient templateChatClient;

    @BeforeEach
    public  void init(@Autowired DeepSeekChatModel chatModel, @Autowired ToolCallbackProvider mcpTools) {
        DeepSeekChatOptions options = DeepSeekChatOptions.builder().model("deepseek-reasoner").temperature(1.9).maxTokens(100).build();
        String systemPromptTemplate = "你是一个{role}；你拥有的技能：{skill}；输出的限制：{restrictive}";
        String userPromptTemplate = "查询用户标识pin为{pin}的用户信息";
        templateChatClient = ChatClient.builder(chatModel).defaultOptions(options).defaultUser(userPromptTemplate).defaultSystem(systemPromptTemplate).defaultTools(tools).defaultToolCallbacks(mcpTools).defaultAdvisors(new SimpleLoggerAdvisor(), new LegalVerification(), PromptChatMemoryAdvisor.builder(chatMemory).build()).build();

        chatClient = ChatClient.builder(chatModel).defaultOptions(options).defaultTools(tools).defaultToolCallbacks(mcpTools).defaultAdvisors(new SimpleLoggerAdvisor(),PromptChatMemoryAdvisor.builder(chatMemory).build()).build();

    }


    @Test
    public void testBoolOut() {
        DeepSeekChatOptions options = DeepSeekChatOptions.builder().model("deepseek-reasoner").temperature(1.9).maxTokens(100).build();
        Boolean isComplain = chatClient
                .prompt()
                .user("你们家的快递迟迟不到,我要退货！")
                .options(options)
                .call()
                .entity(Boolean.class);

        // 分支逻辑
        if (Boolean.TRUE.equals(isComplain)) {
            System.out.println("用户是投诉，转接人工客服！");
        } else {
            System.out.println("用户不是投诉，自动流转客服机器人。");
            // todo 继续调用 客服ChatClient进行对话
        }
    }


    @Test
    public void testCallOut() {
        DeepSeekChatOptions options = DeepSeekChatOptions.builder().model("deepseek-reasoner").temperature(1.9).maxTokens(100).build();
        String content = chatClient
                .prompt()
                .user("我要查询pin为123的用户信息")
                .options(options)
                .advisors(p -> p.param(ChatMemory.CONVERSATION_ID,"1"))
                .call()
                .content();
        System.out.println(content);

        content = chatClient
                .prompt()
                .user("我要查询的pin是多少")
                .options(options)
                .advisors(p -> p.param(ChatMemory.CONVERSATION_ID,"1"))
                .call()
                .content();
        System.out.println(content);


        content = chatClient
                .prompt()
                .user("我要查询的pin是多少")
                .options(options)
                .advisors(p -> p.param(ChatMemory.CONVERSATION_ID,"2"))
                .call()
                .content();
        System.out.println(content);




    }

    @Test
    public void testCallOut2() {
        Scanner scanner = new Scanner(System.in);
        DeepSeekChatOptions options = DeepSeekChatOptions.builder().model("deepseek-reasoner").temperature(1.9).maxTokens(100).build();
        do {
            System.out.println("请输入：");
            String userPrompt = scanner.nextLine();
            if ("exit".equals(userPrompt)) {
                break;
            }
            String content = chatClient
                    .prompt()
                    .user(userPrompt)
                    .options(options)
                    .advisors(p -> p.param(ChatMemory.CONVERSATION_ID,"1"))
                    .call()
                    .content();
            System.out.println("输出：" + content);
        } while (true);



    }


    @Test
    public void testStreamOut() {
        DeepSeekChatOptions options = DeepSeekChatOptions.builder().model("deepseek-reasoner").temperature(1.9).build();
        Flux<String> content = chatClient
                .prompt()
                .user("使用github工具，对比github上项目springAi-learn中master与test1，并对相较于master，test1不同的代码进行代码评审")
                .options(options)
                .stream()
                .content();
        // 阻塞输出
        content.toIterable().forEach(System.out::print);
    }

    @Test
    public void testPromptTemp() {
        DeepSeekChatOptions options = DeepSeekChatOptions.builder().model("deepseek-reasoner").temperature(1.9).maxTokens(5).build();
        Map systemParams = Map.of("role","用户信息查询小助手","skill","依据提供的工具查询用户信息","restrictive","对于用户的个人敏感信息（包括但不限于姓名、手机号、身份证、地址）进行脱敏处理");

        Flux<String> content = templateChatClient
                .prompt()
                .system(p -> p.params(systemParams))
                .user(p -> p.param("pin","123"))
                .options(options)
                .advisors(new SimpleLoggerAdvisor())
                .stream()
                .content();
        // 阻塞输出
        content.toIterable().forEach(System.out::print);



    }

//    @BeforeEach
//    public void init( @Autowired VectorStore vectorStore) {
//        // 1. 声明内容文档
//        Document doc = Document.builder()
//                .text("""
//                预订航班:
//                - 通过我们的网站或移动应用程序预订。
//                - 预订时需要全额付款。
//                - 确保个人信息（姓名、ID 等）的准确性，因为更正可能会产生 25 的费用。
//                """)
//                .build();
//        Document doc2 = Document.builder()
//                .text("""
//                取消预订:
//                - 最晚在航班起飞前 48 小时取消。
//                - 取消费用：经济舱 75 美元，豪华经济舱 50 美元，商务舱 25 美元。
//                - 退款将在 7 个工作日内处理。
//                """)
//                .build();
//
//
//        // 2. 将文本进行向量化，并且存入向量数据库（无需再手动向量化）
//        vectorStore.add(Arrays.asList(doc,doc2));
//    }

    @Test
    public void testEmbadding(@Autowired OllamaEmbeddingModel ollamaEmbeddingModel) {
        float[] embedded = ollamaEmbeddingModel.embed("java是什么？");
        System.out.println(embedded.length);
        System.out.println(Arrays.toString(embedded));
    }

    @Test
    public void testRAG(@Autowired VectorStore vectorStore) {
        DeepSeekChatOptions options = DeepSeekChatOptions.builder().model("deepseek-reasoner").temperature(1.9).maxTokens(100).build();
        String message="退费需要多少费用?";

        String content = chatClient
                .prompt()
                .user(message)
                .options(options)
                .advisors(p -> p.param(ChatMemory.CONVERSATION_ID,"1"))
                .advisors(QuestionAnswerAdvisor.builder(vectorStore)
                        .searchRequest(
                                SearchRequest
                                        .builder().query(message)
                                        .topK(5)
                                        .similarityThreshold(0.3)
                                        .build())
                        .build())
                .call()
                .content();
        System.out.println(content);
    }

    @Test
    public void testMarkdowmRead(@Value("classpath:file/01_第一章 概述.md") Resource resource) {
        MarkdownDocumentReaderConfig config = MarkdownDocumentReaderConfig.builder()
                .withHorizontalRuleCreateDocument(true)     // 分割线创建新document
                .withIncludeCodeBlock(false)                // 代码创建新document
                .withIncludeBlockquote(false)               // 引用创建新document
                .withAdditionalMetadata("filename", resource.getFilename())    // 每个document添加的元数据
                .build();

        MarkdownDocumentReader markdownDocumentReader = new MarkdownDocumentReader(resource, config);
        List<Document> documents = markdownDocumentReader.read();
        for (Document document : documents) {
            System.out.println(document.getText());
            System.out.println("-------------------------------");
        }

    }

    @Test
    public void testTokenTextSplitter(@Value("classpath:file/01_第一章 概述.md") Resource resource, @Autowired VectorStore vectorStore) {
        // 文本读取
        MarkdownDocumentReaderConfig config = MarkdownDocumentReaderConfig.builder()
                .withHorizontalRuleCreateDocument(true)     // 分割线创建新document
                .withIncludeCodeBlock(false)                // 代码创建新document
                .withIncludeBlockquote(false)               // 引用创建新document
                .withAdditionalMetadata("filename", resource.getFilename())    // 每个document添加的元数据
                .build();

        MarkdownDocumentReader markdownDocumentReader = new MarkdownDocumentReader(resource, config);
        List<Document> documents = markdownDocumentReader.read();
        documents.forEach(document -> {
            System.out.println(document.getText());
        });
        System.out.println("=====================================");


        /**
         * chunkSize（默认值：800）
         * 每个文本块的目标大小，以token为单位
         * 这是分割文本时每个块的理想大小，有助于控制输入到模型中的文本长度
         * minChunkSizeChars（默认值：350）
         * 最小块字符数阈值
         * 当块超过这个字符数时，会按照特定符号（如句号、感叹号、问号、换行符等）进行截取
         * 如果块没有超过这个字符数，则不会按照符号截取，保留原块
         * minChunkLengthToEmbed（默认值：5）
         * 嵌入的最小块长度
         * 丢弃短于此长度的文本块（如果去掉换行符等空白字符后，剩余的有效文本长度小于此值，则丢弃该块）
         * maxNumChunks（默认值：10000）
         * 最大块数量
         * 设置最多能分割出多少个块，超过这个数量的文本将被忽略
         * keepSeparator（默认值：true）
         * 是否保留分隔符
         * 控制是否在块中保留分隔符和换行符（\r\n等）
         */

        TokenTextSplitter splitter = new TokenTextSplitter(100, 500, 4, 10000, true);
        List<Document> apply = splitter.apply(documents);
        apply.forEach(System.out::println);

        System.out.println("--------------------------------------------");

        vectorStore.add(apply);

        System.out.println("--------------------------------------------");

        // 3. 相似性查询
        SearchRequest searchRequest = SearchRequest
                .builder().query("前后端分离")
                .topK(5)
                .similarityThreshold(0.3)
                .build();
        List<Document> results = vectorStore.similaritySearch(searchRequest);

        // 4.输出
        results.forEach(System.out::println);
    }

    @Test
    public void testtem() {
        // 示例字符串
        String input = "代码评审：使用github的mcp工具，读取项目{project}中的开发分支{branches}，分析一下相对于master分支所作的改动点，分析出改动点后，对改动点进行代码评审，评审后输出md格式的评审结果和修改意见";

        // 定义正则表达式模式来匹配 {project} 和 {branches}
        Pattern pattern = Pattern.compile("项目\\{([^}]+)\\}中的开发分支\\{([^}]+)\\}");
        Matcher matcher = pattern.matcher(input);

        if (matcher.find()) {
            // 提取匹配的内容
            String project = matcher.group(1);
            String branches = matcher.group(2);

            System.out.println("Project: " + project);
            System.out.println("Branches: " + branches);
        } else {
            System.out.println("未找到匹配的内容");
        }
    }



}
