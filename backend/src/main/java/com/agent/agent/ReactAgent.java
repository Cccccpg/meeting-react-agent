package com.agent.agent;

import com.agent.mcp.McpClient;
import com.agent.mcp.model.McpResponse;
import com.agent.model.Conversation;
import com.agent.model.Message;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class ReactAgent {

    @Autowired
    private ChatClient chatClient;

    @Autowired
    private McpClient mcpClient;

    @Value("${agent.max-iterations:10}")
    private int maxIterations;

    @Value("${agent.max-token-limit:4000}")
    private int maxTokenLimit;

    private String systemPrompt;

    public ReactAgent() throws IOException {
        loadSystemPrompt();
    }

    private void loadSystemPrompt() throws IOException {
        ClassPathResource resource = new ClassPathResource("prompts/react-system.txt");
        this.systemPrompt = resource.getContentAsString(StandardCharsets.UTF_8);
        log.info("System prompt loaded successfully");
    }

    public List<AgentStep> process(String userMessage, List<Message> history) {
        List<AgentStep> steps = new ArrayList<>();

        StringBuilder context = new StringBuilder();
        context.append("Previous conversation:\n");

        for (Message msg : history) {
            context.append(String.format("%s: %s\n\n", msg.getRole(), msg.getContent()));
        }

        context.append("\nNew input: ").append(userMessage).append("\n\n");
        context.append("Current time: ").append(java.time.LocalDateTime.now()).append("\n");
        context.append(mcpClient.getToolsDescription());

        String currentThought = "";

        for (int iteration = 0; iteration < maxIterations; iteration++) {
            log.info("Iteration {}/{}", iteration + 1, maxIterations);

            AgentStep step = new AgentStep();
            step.setIteration(iteration + 1);

            StringBuilder fullPrompt = new StringBuilder();
            fullPrompt.append(systemPrompt).append("\n\n");
            fullPrompt.append(context.toString());
            fullPrompt.append(currentThought);

            log.debug("Sending prompt to LLM...");

            String response = chatClient.prompt()
                    .messages(
                            new SystemMessage(systemPrompt),
                            new UserMessage(fullPrompt.toString()))
                    .call()
                    .content();

            log.debug("LLM response: {}", response);

            if (response.contains("Final Answer:")) {
                step.setType(StepType.FINAL_ANSWER);
                String finalAnswer = response.substring(response.indexOf("Final Answer:") + "Final Answer:".length()).trim();
                step.setContent(finalAnswer);
                steps.add(step);

                context.append("\nFinal Answer: ").append(finalAnswer).append("\n");
                log.info("Task completed with final answer");
                break;
            }

            if (response.contains("Thought:")) {
                step.setType(StepType.THOUGHT);

                String thought = "";
                if (response.contains("Action:")) {
                    thought = response.substring(response.indexOf("Thought:"), response.indexOf("Action:"));
                } else if (response.contains("Final Answer:")) {
                    thought = response.substring(response.indexOf("Thought:"), response.indexOf("Final Answer:"));
                } else {
                    thought = response.substring(response.indexOf("Thought:"));
                }

                thought = thought.replace("Thought:", "").trim();
                step.setContent(thought);
                steps.add(step);

                context.append("\nThought: ").append(thought).append("\n");
                currentThought = thought;
            }

            if (response.contains("Action:")) {
                Map<String, Object> toolCall = parseAction(response);

                step.setType(StepType.ACTION);
                step.setToolName((String) toolCall.get("tool"));
                step.setToolParams((Map<String, Object>) toolCall.get("params"));
                steps.add(step);

                context.append("\nAction: ").append(step.getToolName()).append("\n");
                context.append("Action Input: ").append(step.getToolParams()).append("\n");

                String toolResult = executeTool(step.getToolName(), step.getToolParams());

                AgentStep observationStep = new AgentStep();
                observationStep.setType(StepType.OBSERVATION);
                observationStep.setContent(toolResult);
                steps.add(observationStep);

                context.append("\nObservation: ").append(toolResult).append("\n");
                currentThought = "";
            }

            if (context.length() > maxTokenLimit) {
                String truncated = context.substring(context.length() - maxTokenLimit);
                context = new StringBuilder(truncated);
            }
        }

        return steps;
    }

    private Map<String, Object> parseAction(String response) {
        Map<String, Object> result = new HashMap<>();

        String toolName = "";
        String paramsJson = "{}";

        if (response.contains("Action:")) {
            int actionStart = response.indexOf("Action:");
            int actionEnd = response.indexOf("Action Input:");

            if (actionEnd == -1) {
                actionEnd = response.length();
            }

            toolName = response.substring(actionStart + "Action:".length(), actionEnd).trim();

            if (response.contains("Action Input:")) {
                int inputStart = response.indexOf("Action Input:");

                paramsJson = response.substring(inputStart + "Action Input:".length()).trim();
            }
        }

        result.put("tool", toolName);

        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            Map<String, Object> params = mapper.readValue(paramsJson, Map.class);
            result.put("params", params);
        } catch (Exception e) {
            log.error("Failed to parse action input: {}", paramsJson, e);
            result.put("params", new HashMap<>());
        }

        return result;
    }

    private String executeTool(String toolName, Map<String, Object> params) {
        try {
            return mcpClient.executeTool(toolName, params);
        } catch (Exception e) {
            log.error("Error executing tool {}: {}", toolName, e.getMessage());
            return "Error executing tool: " + e.getMessage();
        }
    }

    public enum StepType {
        THOUGHT,
        ACTION,
        OBSERVATION,
        FINAL_ANSWER
    }

    public static class AgentStep {
        private int iteration;
        private StepType type;
        private String content;
        private String toolName;
        private Map<String, Object> toolParams;

        public int getIteration() { return iteration; }
        public void setIteration(int iteration) { this.iteration = iteration; }

        public StepType getType() { return type; }
        public void setType(StepType type) { this.type = type; }

        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }

        public String getToolName() { return toolName; }
        public void setToolName(String toolName) { this.toolName = toolName; }

        public Map<String, Object> getToolParams() { return toolParams; }
        public void setToolParams(Map<String, Object> toolParams) { this.toolParams = toolParams; }
    }
}
