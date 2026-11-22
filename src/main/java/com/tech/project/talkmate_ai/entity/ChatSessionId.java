package com.tech.project.talkmate_ai.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class ChatSessionId implements Serializable {

    Long projectId;
    Long userId;
}
