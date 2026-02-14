package com.agent.mcp;

import com.agent.mcp.model.McpRequest;
import com.agent.mcp.model.McpResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class McpClient {

    @Value("${mcp.server-url:http://localhost:8081}")
    private String serverUrl;

    @Value("${mcp.connection-timeout:5000}")
    private int connectionTimeout;

    @Value("${mcp.read-timeout:30000}")
    private int readTimeout;

    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;

    private List<McpResponse.Tool> availableTools;

    public McpClient() {
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(connectionTimeout, TimeUnit.MILLISECONDS)
                .readTimeout(readTimeout, TimeUnit.MILLISECONDS)
                .writeTimeout(connectionTimeout, TimeUnit.MILLISECONDS)
                .build();

        this.objectMapper = new ObjectMapper();
    }

    public void initialize() throws IOException {
        log.info("Initializing MCP connection to: {}", serverUrl);
        discoverTools();
    }

    public void discoverTools() throws IOException {
        log.info("Discovering available tools from MCP server...");

        Map<String, Object> params = new HashMap<>();
        McpRequest request = McpRequest.create("tools/list", params);

        McpResponse response = sendRequest(request);

        if (response.getError() != null) {
            throw new IOException("MCP error: " + response.getError().getMessage());
        }

        availableTools = response.getResult().getTools();
        log.info("Discovered {} tools:", availableTools.size());
        availableTools.forEach(tool ->
                log.info("  - {} : {}", tool.getName(), tool.getDescription()));
    }

    public List<McpResponse.Tool> getAvailableTools() {
        return availableTools;
    }

    public McpResponse.Tool getTool(String name) {
        if (availableTools == null) {
            return null;
        }
        return availableTools.stream()
                .filter(tool -> tool.getName().equals(name))
                .findFirst()
                .orElse(null);
    }

    public String executeTool(String toolName, Map<String, Object> arguments) throws IOException {
        log.info("Executing tool: {} with arguments: {}", toolName, arguments);

        Map<String, Object> params = new HashMap<>();
        params.put("name", toolName);
        params.put("arguments", arguments);

        McpRequest request = McpRequest.create("tools/call", params);

        McpResponse response = sendRequest(request);

        if (response.getError() != null) {
            log.error("MCP tool execution error: {}", response.getError().getMessage());
            return "Error: " + response.getError().getMessage();
        }

        McpResponse.Result result = response.getResult();

        if (result.getContent() != null && !result.getContent().isEmpty()) {
            return result.getContent().get(0).getText();
        }

        return "Tool executed successfully";
    }

    private McpResponse sendRequest(McpRequest request) throws IOException {
        String jsonBody = objectMapper.writeValueAsString(request);

        httpRequest httpRequest = new Request.Builder()
                .url(serverUrl + "/mcp")
                .post(RequestBody.create(jsonBody, MediaType.parse("application/json")))
                .build();

        try (Response response = httpClient.newCall(httpRequest).execute()) {
            String responseBody = response.body().string();

            if (!response.isSuccessful()) {
                throw new IOException("HTTP error: " + response.code() + ", body: " + responseBody);
            }

            return objectMapper.readValue(responseBody, McpResponse.class);
        }
    }

    public String getToolsDescription() {
        if (availableTools == null || availableTools.isEmpty()) {
            return "No tools available";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Available Tools:\n");

        for (McpResponse.Tool tool : availableTools) {
            sb.append(String.format("%d. %s - %s\n",
                    availableTools.indexOf(tool) + 1,
                    tool.getName(),
                    tool.getDescription()));

            if (tool.getInputSchema() != null) {
                sb.append("   Input Schema: ").append(tool.getInputSchema()).append("\n");
            }
        }

        return sb.toString();
    }
}
