package com.tech.project.talkmate_ai.service.impl;

import com.tech.project.talkmate_ai.dto.auth.AuthResponse;
import com.tech.project.talkmate_ai.dto.auth.LoginRequest;
import com.tech.project.talkmate_ai.dto.auth.SignupRequest;
import com.tech.project.talkmate_ai.entity.User;
import com.tech.project.talkmate_ai.error.BadRequestException;
import com.tech.project.talkmate_ai.mapper.UserMapper;
import com.tech.project.talkmate_ai.repository.UserRepository;
import com.tech.project.talkmate_ai.service.AuthService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    UserRepository userRepository;
    UserMapper userMapper;
    PasswordEncoder passwordEncoder;

    @Override
    public AuthResponse signup(SignupRequest request) {
        userRepository.findByUsername(request.username()).ifPresent(user -> {
            throw new BadRequestException("User already exists with username: "+request.username());
        });

        User user = userMapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(request.password()));
        user = userRepository.save(user);
        return new AuthResponse("dummy",userMapper.toUserProfileResponse(user));
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        return null;
    }
}
