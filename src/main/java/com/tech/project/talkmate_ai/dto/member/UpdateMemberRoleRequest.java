package com.tech.project.talkmate_ai.dto.member;

import com.tech.project.talkmate_ai.enums.ProjectRole;
import jakarta.validation.constraints.NotNull;

public record UpdateMemberRoleRequest(
        @NotNull ProjectRole projectRole
) {
}
