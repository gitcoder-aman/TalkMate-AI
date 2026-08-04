package com.tech.project.talkmate_ai.entity;

import com.tech.project.talkmate_ai.enums.MessageRole;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
public class ChatMessage {

    Long id;

    ChatSession chatSession;

    String content;

    MessageRole messageRole;

    String toolCalls;  //JSON array of tool called

    Integer tokensUsed;

    Instant createdAt;
}
