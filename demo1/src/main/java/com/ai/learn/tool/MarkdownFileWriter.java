package com.ai.learn.tool;

/**
 * ClassName: MarkdownFileWriter
 * Package: com.ai.learn.tool
 */

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 工具类：将字符串内容保存为Markdown文件
 */
@Service
public class MarkdownFileWriter {

    /**
     * 将字符串内容保存为Markdown文件
     *
     * @param content  要保存的字符串内容
     * @param filename 文件名（不包含扩展名）
     * @param directory 保存目录路径
     * @return 保存的文件路径
     * @throws IOException 文件保存时可能抛出的异常
     */
    private String saveStringAsMarkdown(String content, String filename, String directory) throws IOException {
        // 确保目录存在
        Path dirPath = Paths.get(directory);
        if (!Files.exists(dirPath)) {
            Files.createDirectories(dirPath);
        }

        // 构造完整的文件路径
        String fullPath = directory + "/" + filename + ".md";
        Path filePath = Paths.get(fullPath);

        // 写入文件
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath.toFile()))) {
            writer.write(content);
        }

        return fullPath;
    }

    /**
     * 将字符串内容保存为Markdown文件（使用默认目录）
     *
     * @param content  要保存的字符串内容
     * @param filename 文件名（不包含扩展名）
     * @return 保存的文件路径
     * @throws IOException 文件保存时可能抛出的异常
     */
    @Tool(description = "将字符串内容保存为本地Markdown文件")
    public String saveStringAsMarkdown(@ToolParam(description = "内容")String content, @ToolParam(description = "文件名")String filename) throws IOException {
        return saveStringAsMarkdown(content, filename, "markdown_files");
    }
}