package com.tech.project.talkmate_ai.service.impl;

import com.tech.project.talkmate_ai.dto.auth.UserProfileResponse;
import com.tech.project.talkmate_ai.dto.subscription.UsageTodayResponse;
import com.tech.project.talkmate_ai.service.UserService;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {
    @Override
    public UserProfileResponse getProfile(Long id) {
        return null;
    }
}
