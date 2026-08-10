package com.tech.project.talkmate_ai.dto.member;

import com.tech.project.talkmate_ai.enums.ProjectRole;

import java.time.Instant;

public record MemberResponse(
        Long id,
        String email,
        String name,
        String avatarUrl,
        ProjectRole projectRole,
        Instant invitedAt
) {
}
