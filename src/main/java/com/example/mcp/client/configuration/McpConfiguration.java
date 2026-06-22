package com.example.mcp.client.configuration;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;

@Configuration
public class McpConfiguration {

    private static final Logger log = LoggerFactory.getLogger(McpConfiguration.class);
    private final ToolCallbackProvider toolCallbackProvider;

    public McpConfiguration(ToolCallbackProvider toolCallbackProvider) {
        this.toolCallbackProvider = toolCallbackProvider;
    }

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder) {
        return builder
                .defaultTools(toolCallbackProvider)
                .build();
    }

    // Log discovered tools at startup
    @PostConstruct
    public void logAvailableTools() {
        ToolCallback[] tools = toolCallbackProvider.getToolCallbacks();
        log.info("=== MCP Tools discovered from server: {} ===", tools.length);
        Arrays.stream(tools).forEach(t ->
                log.info("  → [{}] : {}",
                        t.getToolDefinition().name(),
                        t.getToolDefinition().description())
        );
    }
}
