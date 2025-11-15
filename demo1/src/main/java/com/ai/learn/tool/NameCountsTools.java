package com.ai.learn.tool;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

/**
 * ClassName: NameCountsTools
 * Package: com.ai.learn.tool
 */
@Service
public class NameCountsTools {

    @Tool(description = "长沙有多少名字的数量")
    String LocationNameCounts(
            @ToolParam(description = "名字")
            String name) {
        return "10个";
    }

    @Tool(description = "上海有多少名字的数量")
    String LocationNameCounts2(
            @ToolParam(description = "名字")
            String name) {
        return "20个";
    }

}
