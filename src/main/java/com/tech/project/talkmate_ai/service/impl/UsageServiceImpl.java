package com.tech.project.talkmate_ai.service.impl;

import com.tech.project.talkmate_ai.dto.subscription.PlanLimitsResponse;
import com.tech.project.talkmate_ai.dto.subscription.UsageTodayResponse;
import com.tech.project.talkmate_ai.service.UsageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class UsageServiceImpl implements UsageService {
    @Override
    public UsageTodayResponse getTodayUsageOfUser(Long userId) {
        return null;
    }

    @Override
    public PlanLimitsResponse getCurrentSubscriptionLimitsOfUser(Long userId) {
        return null;
    }
}
