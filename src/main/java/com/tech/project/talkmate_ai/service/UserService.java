package com.tech.project.talkmate_ai.service;

import com.tech.project.talkmate_ai.dto.auth.UserProfileResponse;
import com.tech.project.talkmate_ai.dto.subscription.UsageTodayResponse;

public interface UserService {
    UserProfileResponse getProfile(Long id);
}
