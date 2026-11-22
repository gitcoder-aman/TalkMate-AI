package com.tech.project.talkmate_ai.repository;

import com.tech.project.talkmate_ai.entity.ChatEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatEventRepository extends JpaRepository<ChatEvent,Long> {
}
