package com.agent.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StreamResponse {
    private String type;
    private String content;
    private String toolName;
    private java.util.Map<String, Object> toolParams;
    private java.util.Map<String, Object> toolResult;
    private boolean done;
}
