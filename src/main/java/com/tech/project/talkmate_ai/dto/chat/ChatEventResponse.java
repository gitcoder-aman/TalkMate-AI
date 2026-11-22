package com.tech.project.talkmate_ai.dto.chat;

import com.tech.project.talkmate_ai.enums.ChatEventType;

public record ChatEventResponse(
        Long id,
        ChatEventType type,
        Integer sequenceOrder,
        String content,
        String filePath,
        String metadata
) {
}
