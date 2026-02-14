package com.agent.service;

import com.agent.model.Conversation;
import com.agent.repository.ConversationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConversationService {

    private final ConversationRepository conversationRepository;

    public List<Conversation> getUserConversations(String userId) {
        return conversationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public Optional<Conversation> getConversation(String conversationId, String userId) {
        return conversationRepository.findByIdAndUserId(conversationId, userId);
    }

    @Transactional
    public Conversation createConversation(String userId, String title) {
        Conversation conversation = Conversation.builder()
                .userId(userId)
                .title(title)
                .build();
        return conversationRepository.save(conversation);
    }

    @Transactional
    public Conversation updateTitle(String conversationId, String userId, String newTitle) {
        Conversation conversation = conversationRepository.findByIdAndUserId(conversationId, userId)
                .orElseThrow(() -> new RuntimeException("Conversation not found"));

        conversation.setTitle(newTitle);
        return conversationRepository.save(conversation);
    }

    @Transactional
    public void deleteConversation(String conversationId, String userId) {
        Conversation conversation = conversationRepository.findByIdAndUserId(conversationId, userId)
                .orElseThrow(() -> new RuntimeException("Conversation not found"));

        conversationRepository.delete(conversation);
    }

    @Transactional
    public void touchConversation(String conversationId) {
        conversationRepository.findById(conversationId).ifPresent(conversation ->
                conversationRepository.save(conversation));
    }
}
