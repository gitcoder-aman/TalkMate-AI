package com.tech.project.talkmate_ai.service.impl;

import com.stripe.StripeClient;
import com.stripe.exception.StripeException;
import com.stripe.model.StripeObject;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import com.tech.project.talkmate_ai.config.PaymentConfig;
import com.tech.project.talkmate_ai.dto.subscription.CheckOutRequest;
import com.tech.project.talkmate_ai.dto.subscription.CheckOutResponse;
import com.tech.project.talkmate_ai.dto.subscription.PortalResponse;
import com.tech.project.talkmate_ai.entity.Plan;
import com.tech.project.talkmate_ai.entity.User;
import com.tech.project.talkmate_ai.error.ResourceNotFoundException;
import com.tech.project.talkmate_ai.repository.PlanRepository;
import com.tech.project.talkmate_ai.repository.UserRepository;
import com.tech.project.talkmate_ai.security.AuthUtil;
import com.tech.project.talkmate_ai.service.PaymentProcessor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class StripePaymentProcessor implements PaymentProcessor {

    private final AuthUtil authUtil;
    private final PlanRepository planRepository;
    private final UserRepository userRepository;

    @Value("${stripe.api.secret}")
    private String stripeSecretKey;

    @Value("${client.url}")
    private String frontendUrl;

    @Override
    public CheckOutResponse createCheckoutSessionUrl(CheckOutRequest checkOutRequest) {
        Plan plan = planRepository.findById(checkOutRequest.planId()).orElseThrow(() ->
                new ResourceNotFoundException("Plan ", checkOutRequest.planId().toString()));

        Long userId = authUtil.getCurrentUserId();

        User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("user", userId.toString()));

        StripeClient client = new StripeClient(stripeSecretKey);

        var params = SessionCreateParams.builder()
                .addLineItem(
                        SessionCreateParams.LineItem.builder().setPrice(plan.getStripePriceId()).setQuantity(1L).build())
                .setMode(SessionCreateParams.Mode.SUBSCRIPTION)
                .setSubscriptionData(
                        new SessionCreateParams.SubscriptionData.Builder()
                                .setBillingMode(SessionCreateParams.SubscriptionData.BillingMode.builder()
                                        .setType(SessionCreateParams.SubscriptionData.BillingMode.Type.FLEXIBLE)
                                        .build()
                                ).build()
                )
                .setSuccessUrl(frontendUrl + "/success.html?session_id={CHECKOUT_SESSION_ID}")
                .setCancelUrl(frontendUrl + "/cancel.html")
                .putMetadata("userId", userId.toString())
                .putMetadata("planId", plan.getId().toString());
        try {

            String stripeCustomerId = user.getStripeCustomerId();
            if(stripeCustomerId == null || stripeCustomerId.isEmpty()){
                params.setCustomerEmail(user.getUsername());
            }else{
                params.setCustomer(stripeCustomerId);
            }
            Session session = client.v1().checkout().sessions().create(params.build()); //making api call to the Stripe Backend
            return new CheckOutResponse(session.getUrl());
        } catch (StripeException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public PortalResponse openCustomerPortal(Long userId) {
        return null;
    }

    @Override
    public void handleWebhookEvent(String type, StripeObject stripeObject, Map<String, String> metadata) {

    }
}
