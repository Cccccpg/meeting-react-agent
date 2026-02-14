package com.agent.repository;

import com.agent.model.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConversationRepository extends JpaRepository<Conversation, String> {

    List<Conversation> findByUserIdOrderByCreatedAtDesc(String userId);

    Optional<Conversation> findByIdAndUserId(String id, String userId);

    boolean existsByUserId(String userId);
}
