package com.agent.mcp.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class McpRequest {
    @JsonProperty("jsonrpc")
    private String jsonrpc;

    @JsonProperty("id")
    private String id;

    @JsonProperty("method")
    private String method;

    @JsonProperty("params")
    private Map<String, Object> params;

    public static McpRequest create(String method, Map<String, Object> params) {
        return McpRequest.builder()
                .jsonrpc("2.0")
                .id(java.util.UUID.randomUUID().toString())
                .method(method)
                .params(params)
                .build();
    }
}
