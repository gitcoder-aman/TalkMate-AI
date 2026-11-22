package com.tech.project.talkmate_ai.service;

import com.stripe.model.StripeObject;
import com.tech.project.talkmate_ai.dto.subscription.CheckOutRequest;
import com.tech.project.talkmate_ai.dto.subscription.CheckOutResponse;
import com.tech.project.talkmate_ai.dto.subscription.PortalResponse;

import java.util.Map;

public interface PaymentProcessor {

    CheckOutResponse createCheckoutSessionUrl(CheckOutRequest checkOutRequest);

    PortalResponse openCustomerPortal();

    void handleWebhookEvent(String type, StripeObject stripeObject, Map<String, String> metadata);
}
