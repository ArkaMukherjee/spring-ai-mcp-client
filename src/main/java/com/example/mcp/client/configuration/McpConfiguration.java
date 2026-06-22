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
        ChatClient.Builder configuredBuilder = builder;
        
        try {
            ToolCallback[] tools = toolCallbackProvider.getToolCallbacks();
            if (tools != null && tools.length > 0) {
                configuredBuilder = configuredBuilder.defaultTools(toolCallbackProvider);
            } else {
                log.info("No MCP tools available, configuring ChatClient without tools");
            }
        } catch (Exception e) {
            log.warn("Failed to load MCP tools, configuring ChatClient without tools: {}", e.getMessage());
        }
        
        return configuredBuilder.build();
    }

    /**
     * Log discovered tools at startup.
     * Enables debugging of MCP tool discovery and availability.
     */
    @PostConstruct
    public void logAvailableTools() {
        try {
            ToolCallback[] tools = toolCallbackProvider.getToolCallbacks();
            log.info("=== MCP Tools discovered from server: {} ===", tools.length);
            Arrays.stream(tools).forEach(t ->
                    log.info("  → [{}] : {}",
                            t.getToolDefinition().name(),
                            t.getToolDefinition().description())
            );
        } catch (Exception e) {
            log.warn("Unable to log available tools: {}", e.getMessage());
        }
    }
}

