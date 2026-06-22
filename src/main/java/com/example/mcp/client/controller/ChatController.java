package com.example.mcp.client.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/mcp")
public class ChatController {

    private static final Logger log = LoggerFactory.getLogger(ChatController.class);
    
    private final ChatClient chatClient;

    public ChatController(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    /**
     * Ask a question to the MCP-enabled ChatClient.
     * The ChatClient will use available MCP tools to enhance the response.
     *
     * @param prompt The user's question or prompt
     * @return The assistant's response content
     */
    @GetMapping("/ask")
    public String ask(@RequestParam String prompt) {
        log.debug("Received MCP ask request with prompt: {}", prompt);
        
        try {
            String response = chatClient.prompt(prompt)
                    .call()
                    .content();
            
            log.debug("MCP response generated successfully");
            return response;
        } catch (Exception e) {
            log.error("Error processing MCP request", e);
            return "Error: " + e.getMessage();
        }
    }

    /**
     * Health check endpoint.
     *
     * @return Health status
     */
    @GetMapping("/health")
    public String health() {
        return "MCP Client is healthy";
    }
}

