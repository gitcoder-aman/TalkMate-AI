package com.tech.project.talkmate_ai.service;

import com.tech.project.talkmate_ai.dto.subscription.CheckOutRequest;
import com.tech.project.talkmate_ai.dto.subscription.CheckOutResponse;
import com.tech.project.talkmate_ai.dto.subscription.PortalResponse;
import com.tech.project.talkmate_ai.dto.subscription.SubscriptionResponse;

public interface SubscriptionService {
    SubscriptionResponse getCurrentSubscription(Long userId);

    CheckOutResponse createCheckoutSessionUrl(CheckOutRequest checkOutRequest, Long userId);

    PortalResponse openCustomerPortal(Long userId);
}
