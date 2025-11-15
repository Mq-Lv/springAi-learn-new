package com.ai.learn.test;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * ClassName: test2
 * Package: com.ai.learn.test
 */
public class test2 {
    public static void main(String[] args) {
        // 示例字符串
        String input = "代码评审：使用github的mcp工具，读取项目project中的开发分支branches，分析一下相对于master分支所作的改动点，分析出改动点后，对改动点进行代码评审，评审后输出md格式的评审结果和修改意见";

        // 定义正则表达式模式来匹配 {project} 和 {branches}
        String regex = "读取项目([\\w\\-\\.]+)中的开发分支([\\w\\-\\./]+)";
        Pattern pattern = Pattern.compile(regex);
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
