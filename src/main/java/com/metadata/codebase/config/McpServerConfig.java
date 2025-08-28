package com.metadata.codebase.config;

import com.metadata.codebase.mcp.CodeBaseTool;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class McpServerConfig {

    @Bean
    public CodeBaseTool codeBaseTool() {
        return new CodeBaseTool();
    }

    @Bean
    public ToolCallbackProvider toolCallbackProvider(CodeBaseTool codeBaseTool) {
        return MethodToolCallbackProvider.builder().toolObjects(codeBaseTool).build();
    }

}
