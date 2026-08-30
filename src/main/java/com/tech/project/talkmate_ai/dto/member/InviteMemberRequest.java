package com.tech.project.talkmate_ai.dto.member;

import com.tech.project.talkmate_ai.enums.ProjectRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record InviteMemberRequest(
       @Email @NotBlank String username,
       @NotNull ProjectRole projectRole
) {
}
