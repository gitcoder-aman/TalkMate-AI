package com.tech.project.talkmate_ai.service.impl;

import com.tech.project.talkmate_ai.dto.subscription.CheckOutRequest;
import com.tech.project.talkmate_ai.dto.subscription.CheckOutResponse;
import com.tech.project.talkmate_ai.dto.subscription.PortalResponse;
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

    @Override
    public CheckOutResponse createCheckoutSessionUrl(CheckOutRequest checkOutRequest, Long userId) {
        return null;
    }

    @Override
    public PortalResponse openCustomerPortal(Long userId) {
        return null;
    }
}
