package com.tech.project.talkmate_ai.dto.auth;

public record UserProfileResponse(
        Long id,
        String username,
        String name
) {
}
