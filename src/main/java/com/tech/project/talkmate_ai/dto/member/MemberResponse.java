package com.tech.project.talkmate_ai.dto.member;

import com.tech.project.talkmate_ai.enums.ProjectRole;

import java.time.Instant;

public record MemberResponse(
        Long userId,
        String username,
        String name,
        ProjectRole projectRole,
        Instant invitedAt
) {
}
