package com.tech.project.talkmate_ai.service;

import com.tech.project.talkmate_ai.dto.auth.AuthResponse;
import com.tech.project.talkmate_ai.dto.auth.LoginRequest;
import com.tech.project.talkmate_ai.dto.auth.SignupRequest;

public interface AuthService {
    AuthResponse signup(SignupRequest request);

    AuthResponse login(LoginRequest request);
}
