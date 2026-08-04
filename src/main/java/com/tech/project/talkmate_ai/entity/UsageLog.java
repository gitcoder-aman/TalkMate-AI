package com.tech.project.talkmate_ai.entity;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
public class UsageLog {

    Long id;

    User user;

    Project project;

    String action;

    Integer tokensUsed;

    Integer durationMs;

    String metadata; //JSON of {model_used,prompt_used}

    Instant createdAt;
}
