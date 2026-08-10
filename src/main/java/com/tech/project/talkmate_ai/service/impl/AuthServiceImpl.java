package com.tech.project.talkmate_ai.service.impl;

import com.tech.project.talkmate_ai.dto.auth.AuthResponse;
import com.tech.project.talkmate_ai.dto.auth.LoginRequest;
import com.tech.project.talkmate_ai.dto.auth.SignupRequest;
import com.tech.project.talkmate_ai.service.AuthService;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {
    @Override
    public AuthResponse signup(SignupRequest request) {
        return null;
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        return null;
    }
}
