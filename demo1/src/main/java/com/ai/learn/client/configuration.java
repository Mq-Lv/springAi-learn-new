package com.ai.learn.client;

import com.ai.learn.advisor.LegalVerification;
import com.ai.learn.tool.MarkdownFileWriter;
import com.ai.learn.tool.NameCountsTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.PromptChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.ai.deepseek.DeepSeekChatOptions;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.context.annotation.Bean;

/**
 * ClassName: configuration
 * Package: com.ai.learn.client
 */
@SpringBootConfiguration
public class configuration {
    // 推理模型最大token65536
    @Bean
    public ChatClient taskDivideClient(MarkdownFileWriter tools, ChatMemory chatMemory, DeepSeekChatModel chatModel, ToolCallbackProvider mcpTools) {
        DeepSeekChatOptions options = DeepSeekChatOptions.builder().model("deepseek-chat").temperature(1.0).maxTokens(8192).build();

        return  ChatClient.builder(chatModel)
                .defaultOptions(options)
                .defaultSystem("""
                            编程助手任务划分
                            具体要求：根据用户内内容识别任务类型，如果是代码评审，请提取出项目名称（project）和分支名称（branch）
                            可选任务类型：代码评审（REVIEW）、用户信息查询（QUERY）、其他(OTHER)
                            """)
                .defaultAdvisors(
                        PromptChatMemoryAdvisor.builder(chatMemory).build(),new SimpleLoggerAdvisor()
                )
                .build();
    }


    @Bean
    public ChatClient reviewClient(MarkdownFileWriter tools, ChatMemory chatMemory, DeepSeekChatModel chatModel, ToolCallbackProvider mcpTools) {
        DeepSeekChatOptions options = DeepSeekChatOptions.builder().model("deepseek-chat").temperature(1.0).maxTokens(8192).build();
        /** chatClient构建*/
        ChatClient.Builder builder = ChatClient.builder(chatModel)
                .defaultOptions(options)
                .defaultTools(tools)
                .defaultToolCallbacks(mcpTools)
                // 对话拦截：SimpleLoggerAdvisor日志打印、PromptChatMemoryAdvisor上下文记忆、输入参数校验
                .defaultAdvisors(new SimpleLoggerAdvisor(), PromptChatMemoryAdvisor.builder(chatMemory).build(),  new LegalVerification());
        /** 系统与用户提示词模板 */
        String systemPromptTemplate = "你是一个{role}；你拥有的技能：{skill}；步骤：{step}；输出限制：{restrictive}";
        String userPromptTemplate = "代码评审：使用github的mcp工具，读取项目{project}中的开发分支{branch}，分析一下相对于master分支所作的改动点，分析出改动点后，对改动点进行代码评审，评审后输出md格式的评审结果和修改意见";
        builder.defaultSystem(systemPromptTemplate);
        builder.defaultUser(userPromptTemplate);
        //

        ChatClient chatClient = builder.build();
        return chatClient;
    }

    @Bean
    public ChatClient userQueryClient(MarkdownFileWriter tools, ChatMemory chatMemory, DeepSeekChatModel chatModel, ToolCallbackProvider mcpTools) {
        DeepSeekChatOptions options = DeepSeekChatOptions.builder().model("deepseek-chat").temperature(1.0).maxTokens(8192).build();

        return  ChatClient.builder(chatModel)
                .defaultOptions(options)
                .defaultSystem("""
                            用户信息查询
                            具体要求：根据用户提供的pin，使用工具查询用户信息
                            输出限制：对于用户的个人敏感信息（包括但不限于姓名、手机号、身份证、地址）进行脱敏处理
                            """)
                .defaultAdvisors(
                        PromptChatMemoryAdvisor.builder(chatMemory).build(),new SimpleLoggerAdvisor()
                )
                .defaultTools(tools)
                .defaultToolCallbacks(mcpTools)
                .build();
    }

    @Bean
    public ChatClient chatClient(MarkdownFileWriter tools, ChatMemory chatMemory, DeepSeekChatModel chatModel, ToolCallbackProvider mcpTools) {
        DeepSeekChatOptions options = DeepSeekChatOptions.builder().model("deepseek-chat").temperature(1.9).maxTokens(8192).build();

        return  ChatClient.builder(chatModel)
                .defaultOptions(options)
                .defaultAdvisors(
                        PromptChatMemoryAdvisor.builder(chatMemory).build(),new SimpleLoggerAdvisor()
                )
                .defaultTools(tools)
                .defaultToolCallbacks(mcpTools)
                .build();
    }




}
