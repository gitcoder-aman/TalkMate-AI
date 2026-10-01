package com.tech.project.talkmate_ai.service.impl;

import com.tech.project.talkmate_ai.dto.subscription.SubscriptionResponse;
import com.tech.project.talkmate_ai.service.SubscriptionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class SubscriptionServiceImpl implements SubscriptionService {
    @Override
    public SubscriptionResponse getCurrentSubscription(Long userId) {
        return null;
    }

}
