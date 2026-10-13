package com.tech.project.talkmate_ai.service;

import com.tech.project.talkmate_ai.dto.subscription.CheckOutRequest;
import com.tech.project.talkmate_ai.dto.subscription.CheckOutResponse;
import com.tech.project.talkmate_ai.dto.subscription.PortalResponse;
import com.tech.project.talkmate_ai.dto.subscription.SubscriptionResponse;
import com.tech.project.talkmate_ai.enums.SubscriptionStatus;

import java.time.Instant;

public interface SubscriptionService {
    SubscriptionResponse getCurrentSubscription();

    void activateSubscription(Long userId, Long planId, String subscriptionId, String customerId);

    void updateSubscription(String gatewaySubscriptionId, SubscriptionStatus status, Instant periodStart, Instant periodEnd, Boolean cancelAtPeriodEnd, Long planId);

    void cancelSubscription(String gatewaySubscriptionId);

    void renewSubscriptionPeriod(String subId, Instant periodStart, Instant periodEnd);

    void markSubscriptionPastDue(String subId);

    boolean canCreateNewProject();
}
