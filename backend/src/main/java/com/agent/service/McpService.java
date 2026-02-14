package com.agent.service;

import com.agent.mcp.McpClient;
import com.agent.mcp.model.McpResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class McpService {

    private final McpClient mcpClient;

    @EventListener(ApplicationReadyEvent.class)
    public void initialize() {
        try {
            log.info("Initializing MCP connection...");
            mcpClient.initialize();
            log.info("MCP connection initialized successfully");
        } catch (IOException e) {
            log.error("Failed to initialize MCP connection: {}", e.getMessage(), e);
            log.warn("The agent will continue but tool calling may not work properly");
        }
    }

    public List<McpResponse.Tool> getAvailableTools() {
        return mcpClient.getAvailableTools();
    }

    public String getToolsDescription() {
        return mcpClient.getToolsDescription();
    }
}
