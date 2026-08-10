package com.tech.project.talkmate_ai.dto.member;

import com.tech.project.talkmate_ai.enums.ProjectRole;

public record InviteMemberRequest(
        String email,
        ProjectRole projectRole
) {
}
