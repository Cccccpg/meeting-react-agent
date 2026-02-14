package com.agent.controller;

import com.agent.model.Conversation;
import com.agent.model.Message;
import com.agent.service.ConversationService;
import com.agent.service.McpService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/conversations")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class ConversationController {

    private final ConversationService conversationService;
    private final McpService mcpService;

    @PostMapping
    public ResponseEntity<Conversation> createConversation(
            @RequestParam(defaultValue = "default") String userId,
            @RequestParam(defaultValue = "New Conversation") String title) {
        Conversation conversation = conversationService.createConversation(userId, title);
        return ResponseEntity.ok(conversation);
    }

    @GetMapping
    public ResponseEntity<List<Conversation>> getConversations(
            @RequestParam(defaultValue = "default") String userId) {
        List<Conversation> conversations = conversationService.getUserConversations(userId);
        return ResponseEntity.ok(conversations);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Conversation> getConversation(@PathVariable String id) {
        try {
            String userId = "default";
            Conversation conversation = conversationService.getConversation(id, userId)
                    .orElseThrow(() -> new RuntimeException("Conversation not found"));
            return ResponseEntity.ok(conversation);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}/messages")
    public ResponseEntity<List<Message>> getConversationMessages(
            @PathVariable String id,
            @RequestParam(defaultValue = "default") String userId) {
        try {
            List<Message> messages = conversationService.getUserConversations(userId).stream()
                    .filter(c -> c.getId().equals(id))
                    .findFirst()
                    .map(c -> c.getMessages())
                    .orElseThrow(() -> new RuntimeException("Messages not found"));

            return ResponseEntity.ok(messages);
        } catch (Exception e) {
            log.error("Error fetching messages", e);
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Conversation> updateConversationTitle(
            @PathVariable String id,
            @RequestParam(defaultValue = "default") String userId,
            @RequestBody Map<String, String> body) {
        try {
            String newTitle = body.get("title");
            Conversation conversation = conversationService.updateTitle(id, userId, newTitle);
            return ResponseEntity.ok(conversation);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteConversation(
            @PathVariable String id,
            @RequestParam(defaultValue = "default") String userId) {
        try {
            conversationService.deleteConversation(id, userId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getStatus() {
        return ResponseEntity.ok(Map.of(
                "status", "running",
                "tools_available", mcpService.getAvailableTools().size(),
                "mcp_connected", mcpService.getAvailableTools() != null && !mcpService.getAvailableTools().isEmpty()
        ));
    }
}
