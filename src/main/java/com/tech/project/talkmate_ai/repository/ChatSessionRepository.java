package com.tech.project.talkmate_ai.repository;

import com.tech.project.talkmate_ai.entity.ChatSession;
import com.tech.project.talkmate_ai.entity.ChatSessionId;
import com.tech.project.talkmate_ai.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatSessionRepository extends JpaRepository<ChatSession,ChatSessionId> {
    Long user(User user);
}
