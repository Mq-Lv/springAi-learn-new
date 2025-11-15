package com.ai.learn.advisor;

import org.apache.catalina.util.StringUtil;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.AdvisorChain;
import org.springframework.ai.chat.client.advisor.api.BaseAdvisor;
import org.springframework.util.StringUtils;

import java.util.regex.Pattern;

/**
 * ClassName: ReReadingAdvisor
 * Package: com.ai.learn.advisor
 */
public class LegalVerification implements BaseAdvisor {

    @Override
    public int getOrder() {
        return 0;
    }

    @Override
    public ChatClientRequest before(ChatClientRequest chatClientRequest, AdvisorChain advisorChain) {
        // 获得用户输入文本
        String inputQuery = chatClientRequest.prompt().getUserMessage().getText();

        // 正则表达式匹配"为"和"的"之间的内容
        String regex = "读取项目([\\w\\-\\.]+)中的开发分支([\\w\\-\\./]+)";
        Pattern pattern = Pattern.compile(regex);
        java.util.regex.Matcher matcher = pattern.matcher(inputQuery);

        if (matcher.find()) {
            // 提取匹配的内容
            String project = matcher.group(1);
            String branches = matcher.group(2);

            System.out.println("Project: " + project);
            System.out.println("Branches: " + branches);
        } else {
            throw new IllegalArgumentException("输入信息有误");
        }

        return chatClientRequest;
    }

    @Override
    public ChatClientResponse after(ChatClientResponse chatClientResponse, AdvisorChain advisorChain) {
        //我们不做任何处理
        return chatClientResponse;
    }
}
