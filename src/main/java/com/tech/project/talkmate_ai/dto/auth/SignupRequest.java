package com.tech.project.talkmate_ai.dto.auth;

public record SignupRequest(
        String email,
        String name,
        String password
) {
}
