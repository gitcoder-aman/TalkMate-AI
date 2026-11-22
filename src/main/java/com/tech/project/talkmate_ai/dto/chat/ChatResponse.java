package com.tech.project.talkmate_ai.dto.chat;

import com.tech.project.talkmate_ai.entity.ChatEvent;
import com.tech.project.talkmate_ai.entity.ChatSession;
import com.tech.project.talkmate_ai.enums.MessageRole;

import java.time.Instant;
import java.util.List;

public record ChatResponse(
        Long id,
        ChatSession chatSession,
        MessageRole role,
        List<ChatEventResponse>events,
        String content,
        Integer tokensUsed,
        Instant createdAt
) {
}
