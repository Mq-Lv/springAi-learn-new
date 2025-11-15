package com.ai.learn.test;

import com.ai.learn.tool.MarkdownFileWriter;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientResponse;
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
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.Resource;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

/**
 * ClassName: test3
 * Package: com.ai.learn.test
 */
@SpringBootTest
public class test3 {
    @Test
    public void deepSeekChatModelTest(@Autowired DeepSeekChatModel chatModel) {
        ChatClient chatClient =  ChatClient.builder(chatModel).build();
        String content = chatClient
                .prompt()
                .user("java是什么？")
                .call()
                .content();
        System.out.println(content);
    }

    @Test
    public void deepSeekChatModelStreamTest(@Autowired DeepSeekChatModel chatModel) {
        DeepSeekChatOptions options = DeepSeekChatOptions.builder().model("deepseek-reasoner").temperature(1.9).maxTokens(100).build();
        ChatClient chatClient =  ChatClient.builder(chatModel).build();
        Flux<String> content = chatClient
                .prompt()
                .options(options)
                .user("java是什么？")
                .stream()
                .content();
        content.toIterable().forEach(System.out::print);
    }

    // 个性化配置
    @Test
    public void deepSeekChatModelConfigurationTest(@Autowired DeepSeekChatModel chatModel) {
        DeepSeekChatOptions options = DeepSeekChatOptions.builder().model("deepseek-reasoner").temperature(1.9).maxTokens(100).build();
        ChatClient chatClient =  ChatClient.builder(chatModel).build();
        Flux<String> content = chatClient
                .prompt()
                .options(options)
                .user("java是什么？")
                .stream()
                .content();
        content.toIterable().forEach(System.out::print);
    }

    @Test
    public void deepSeekChatModelPromptTest(@Autowired DeepSeekChatModel chatModel) {
        // 系统提示词模板
        String systemPromptTemplate = "你是一个{role}；你拥有的技能：{skill}；输出的限制：{restrictive}";
        // 配置项
        DeepSeekChatOptions options = DeepSeekChatOptions.builder().model("deepseek-reasoner").temperature(1.9).maxTokens(100).build();
        ChatClient chatClient =  ChatClient.builder(chatModel)
                // 默认系统提示词：SYSTEM PROMPT
                .defaultSystem(systemPromptTemplate)
                // 默认用户提示词：USER PROMPT
//                .defaultUser()
                .build();

        Map systemParams = Map.of("role","用户信息查询小助手",
                                 "skill","依据提供的工具查询用户信息",
                                 "restrictive","对于用户的个人敏感信息（包括但不限于姓名、手机号、身份证、地址）进行脱敏处理");
        Flux<String> content = chatClient
                .prompt()
                .options(options)
                .system(p -> p.params(systemParams))
                // 用户提示词
                .user("查询pin为33656244的用户信息")
                .stream()
                .content();
        content.toIterable().forEach(System.out::print);
    }

    @Test
    public void deepSeekChatModelMemoryTest(@Autowired DeepSeekChatModel chatModel, @Autowired ChatMemory chatMemory) {
        ChatClient chatClient =  ChatClient.builder(chatModel)
                .defaultAdvisors(PromptChatMemoryAdvisor.builder(chatMemory).build())
                .build();
        Flux<String> content = chatClient
                .prompt()
                .user("后面的回答都使用”小吕你好“开头")
                // 指定聊天记忆对话 ID
                .advisors(p -> p.param(ChatMemory.CONVERSATION_ID,"id1"))
                .stream()
                .content();
        content.toIterable().forEach(System.out::print);

        System.out.println("----------------------------------------------------------------");
        content = chatClient
                .prompt()
                .user("什么是java？")
                // 继续指定聊天记忆对话 ID
                .advisors(p -> p.param(ChatMemory.CONVERSATION_ID,"id1"))
                .stream()
                .content();
        content.toIterable().forEach(System.out::print);
    }

//    @BeforeEach
//    public void testRAG1(@Value("classpath:file/01_第一章 概述.md") Resource resource, @Autowired VectorStore vectorStore) {
//        // 1. 文本读取
//        MarkdownDocumentReaderConfig config = MarkdownDocumentReaderConfig.builder()
//                .withHorizontalRuleCreateDocument(true)     // 分割线创建新document
//                .withIncludeCodeBlock(false)                // 代码创建新document
//                .withIncludeBlockquote(false)               // 引用创建新document
//                .withAdditionalMetadata("filename", resource.getFilename())    // 每个document添加的元数据
//                .build();
//        MarkdownDocumentReader markdownDocumentReader = new MarkdownDocumentReader(resource, config);
//        List<Document> documents = markdownDocumentReader.read();
//
//        // 2.文本分割
//        TokenTextSplitter splitter = new TokenTextSplitter(100, 500, 4, 10000, true);
//        List<Document> apply = splitter.apply(documents);
//        apply.forEach(System.out::println);
//        System.out.println("--------------------------------------------");
//
//        // 3.向量化存储
//        vectorStore.add(apply);
//    }

    @Test
    public void deepSeekChatModelRAGTest(@Autowired DeepSeekChatModel chatModel, @Autowired ChatMemory chatMemory, @Autowired VectorStore vectorStore) {
        ChatClient chatClient =  ChatClient.builder(chatModel)
                .defaultAdvisors(PromptChatMemoryAdvisor.builder(chatMemory).build())
                .build();
        String message = "java是什么？";

        Flux<String> content = chatClient
                .prompt()
                .system("开发高手")
                .user(message)
                // 指定聊天记忆对话 ID
                .advisors(p -> p.param(ChatMemory.CONVERSATION_ID,"id1"))
                .advisors(QuestionAnswerAdvisor.builder(vectorStore)
                        .searchRequest(
                                SearchRequest
                                        .builder()
                                        .topK(5)
                                        .similarityThreshold(0.3)
                                        .build())
                        .build())
                .stream()
                .content();
        content.toIterable().forEach(System.out::print);

        /**
         * 开发高手
         *
         * Use the conversation memory from the MEMORY section to provide accurate answers.
         *
         * ---------------------
         * MEMORY:
         * ---------------------
         */
        /**
         * java是什么？
         *
         * Context information is below, surrounded by ---------------------
         *
         * ---------------------
         * 客户端程序
         * 根据客户端的不同,我们可以将JAVA的互联网项目运行模式分为CS模式和BS模式
         * 用Java技术来解决相关web互联网领域的技术栈.使用JAVAEE技术体系开发企业级互联网项目. 项目规模和架构模式与JAVASE阶段有着很大的差别. 在互联网项目下,首先需要明白客户端和服务器的概念
         * 模式选择 对于我们JAVA程序员来说,我们开发的是服务端代码,所有无论前端是何种类型的服务端,我们只要按照接口文档要求开发后端功能即可,尤其是在当前前后端分离模式开发为主的时代背景下,我们可以在几乎不接触前端的状态下完成开发
         * ,必须部署在一起
         * ---------------------
         *
         * Given the context and provided history information and not prior knowledge,
         * reply to the user comment. If the answer is not in the context, inform
         * the user that you can't answer the question.
         */
    }

    @Test
    public void deepSeekChatModelToolTest(@Autowired DeepSeekChatModel chatModel, @Autowired MarkdownFileWriter  tools) {
        DeepSeekChatOptions options = DeepSeekChatOptions.builder().model("deepseek-reasoner").temperature(1.9).build();
        ChatClient chatClient =  ChatClient.builder(chatModel).defaultTools(tools).build();
        String content = chatClient
                .prompt()
                .options(options)
                .system("输出以markdowm形式输出，并且使用提供给你的工具，将输出保存到本地")
                .user("解释什么是消费金融")
                .call()
                .content();
        System.out.println( content);
    }

    @Test
    public void deepSeekChatModelMCPTest(@Autowired DeepSeekChatModel chatModel, @Autowired ToolCallbackProvider mcpTools, @Autowired MarkdownFileWriter tools) {
        DeepSeekChatOptions options = DeepSeekChatOptions.builder().model("deepseek-reasoner").temperature(1.9).build();
        ChatClient chatClient =  ChatClient.builder(chatModel)
                .defaultTools(tools)
                .defaultToolCallbacks(mcpTools)
                .build();
        String content = chatClient
                .prompt()
                .options(options)
                .system("输出以markdowm形式输出，并且使用提供给你的工具，将输出保存到本地")
                .user("使用提供给你的工具查询用户Mq-Lv的springAi-learn项目，并简述项目")
                .call()
                .content();
        System.out.println( content);
    }

}
