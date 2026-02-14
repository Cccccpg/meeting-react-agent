package com.agent.controller;

import com.agent.service.McpService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping
@RequiredArgsConstructor
public class HealthController {

    private final McpService mcpService;

    @GetMapping
    public Map<String, Object> home() {
        Map<String, Object> response = new HashMap<>();
        response.put("service", "Spring ReAct Agent");
        response.put("version", "1.0.0");
        response.put("timestamp", LocalDateTime.now());
        response.put("mcp_tools", mcpService.getAvailableTools().size());
        return response;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("timestamp", LocalDateTime.now());
        response.put("mcp_connected", mcpService.getAvailableTools() != null && !mcpService.getAvailableTools().isEmpty());
        return response;
    }
}
