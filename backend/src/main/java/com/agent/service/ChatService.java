package com.agent.service;

import com.agent.agent.ReactAgent;
import com.agent.model.*;
import com.agent.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {

    private final ReactAgent reactAgent;
    private final ConversationService conversationService;
    private final MessageRepository messageRepository;
    private final McpClient mcpClient;

    private final Map<String, List<StreamCallback>> activeStreams = new ConcurrentHashMap<>();

    @Transactional
    public ChatResponse processChat(ChatRequest request) throws Exception {
        String conversationId = request.getConversationId();
        Conversation conversation;

        if (conversationId == null || conversationId.isEmpty()) {
            conversation = conversationService.createConversation(
                    request.getUserId(),
                    request.getMessage().substring(0, Math.min(50, request.getMessage()))
            );
        } else {
            conversation = conversationService.getConversation(conversationId, request.getUserId())
                    .orElseThrow(() -> new RuntimeException("Conversation not found"));
        }

        Message userMessage = Message.builder()
                .conversation(conversation)
                .role(Message.MessageRole.USER)
                .content(request.getMessage())
                .build();
        messageRepository.save(userMessage);

        List<Message> history = messageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId);
        List<ReactAgent.AgentStep> steps = reactAgent.process(request.getMessage(), history);

        StringBuilder fullResponse = new StringBuilder();

        for (ReactAgent.AgentStep step : steps) {
            if (step.getType() == ReactAgent.StepType.FINAL_ANSWER) {
                fullResponse.append(step.getContent());
            }
        }

        Message assistantMessage = Message.builder()
                .conversation(conversation)
                .role(Message.MessageRole.ASSISTANT)
                .content(fullResponse.toString())
                .build();
        messageRepository.save(assistantMessage);

        return ChatResponse.builder()
                .conversationId(conversation.getId())
                .messageId(assistantMessage.getId())
                .content(fullResponse.toString())
                .done(true)
                .build();
    }

    public void processChatStream(ChatRequest request, StreamCallback callback) throws Exception {
        String streamId = java.util.UUID.randomUUID().toString();
        activeStreams.computeIfAbsent(streamId, k -> new ArrayList<>()).add(callback);

        try {
            String conversationId = request.getConversationId();
            Conversation conversation;

            if (conversationId == null || conversationId.isEmpty()) {
                conversation = conversationService.createConversation(
                        request.getUserId(),
                        request.getMessage().substring(0, Math.min(50, request.getMessage()))
                );
                callback.onEvent(StreamResponse.builder()
                        .type("conversation_created")
                        .content(conversation.getId())
                        .build());
            } else {
                conversation = conversationService.getConversation(conversationId, request.getUserId())
                        .orElseThrow(() -> new RuntimeException("Conversation not found"));
            }

            Message userMessage = Message.builder()
                    .conversation(conversation)
                    .role(Message.MessageRole.USER)
                    .content(request.getMessage())
                    .build();
            messageRepository.save(userMessage);

            callback.onEvent(StreamResponse.builder()
                    .type("user_message")
                    .content(request.getMessage())
                    .build());

            List<Message> history = messageRepository.findByConversationIdOrderByCreatedAtAsc(conversation.getId());
            List<ReactAgent.AgentStep> steps = reactAgent.process(request.getMessage(), history);

            StringBuilder fullResponse = new StringBuilder();

            for (ReactAgent.AgentStep step : steps) {
                Map<String, Object> extraData = new HashMap<>();
                extraData.put("iteration", step.getIteration());

                if (step.getType() == ReactAgent.StepType.THOUGHT) {
                    callback.onEvent(StreamResponse.builder()
                            .type("thought")
                            .content(step.getContent())
                            .build());
                } else if (step.getType() == ReactAgent.StepType.ACTION) {
                    callback.onEvent(StreamResponse.builder()
                            .type("action")
                            .toolName(step.getToolName())
                            .toolParams(step.getToolParams())
                            .build());
                } else if (step.getType() == ReactAgent.StepType.OBSERVATION) {
                    callback.onEvent(StreamResponse.builder()
                            .type("observation")
                            .content(step.getContent())
                            .build());
                } else if (step.getType() == ReactAgent.StepType.FINAL_ANSWER) {
                    fullResponse.append(step.getContent());

                    simulateTypingEffect(step.getContent(), callback);
                }
            }

            Message assistantMessage = Message.builder()
                    .conversation(conversation)
                    .role(Message.MessageRole.ASSISTANT)
                    .content(fullResponse.toString())
                    .build();
            messageRepository.save(assistantMessage);

            callback.onEvent(StreamResponse.builder()
                    .type("done")
                    .conversationId(conversation.getId())
                    .messageId(assistantMessage.getId())
                    .build());

        } finally {
            activeStreams.remove(streamId);
        }
    }

    private void simulateTypingEffect(String text, StreamCallback callback) {
        callback.onEvent(StreamResponse.builder()
                .type("message_start")
                .build());

        String[] sentences = text.split("(?<=[.!?\\n])\\s+");
        StringBuilder accumulated = new StringBuilder();

        for (String sentence : sentences) {
            accumulated.append(sentence).append(" ");

            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }

            callback.onEvent(StreamResponse.builder()
                    .type("message_content")
                    .content(accumulated.toString())
                    .build());
        }

        callback.onEvent(StreamResponse.builder()
                .type("message_end")
                .content(text)
                .build());
    }

    public interface StreamCallback {
        void onEvent(StreamResponse response);
    }

    @Transactional
    public List<Message> getConversationHistory(String conversationId, String userId) {
        conversationService.getConversation(conversationId, userId)
                .orElseThrow(() -> new RuntimeException("Conversation not found"));

        return messageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId);
    }
}
