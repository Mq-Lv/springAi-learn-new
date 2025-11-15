package com.ai.mcp.tool;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.context.annotation.Bean;

/**
 * ClassName: configerration
 * Package: com.ai.mcp.tool
 */
@SpringBootConfiguration
public class McpServerConfiguration {

    @Bean
    public ToolCallbackProvider UserTools (UserTool tool){
        return  MethodToolCallbackProvider.builder().toolObjects(tool).build();
    }
}
