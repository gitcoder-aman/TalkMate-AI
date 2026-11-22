package com.tech.project.talkmate_ai.service.impl;

import com.stripe.StripeClient;
import com.stripe.exception.StripeException;
import com.stripe.model.*;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import com.tech.project.talkmate_ai.dto.subscription.CheckOutRequest;
import com.tech.project.talkmate_ai.dto.subscription.CheckOutResponse;
import com.tech.project.talkmate_ai.dto.subscription.PortalResponse;
import com.tech.project.talkmate_ai.entity.Plan;
import com.tech.project.talkmate_ai.entity.User;
import com.tech.project.talkmate_ai.enums.SubscriptionStatus;
import com.tech.project.talkmate_ai.error.BadRequestException;
import com.tech.project.talkmate_ai.error.ResourceNotFoundException;
import com.tech.project.talkmate_ai.repository.PlanRepository;
import com.tech.project.talkmate_ai.repository.UserRepository;
import com.tech.project.talkmate_ai.security.AuthUtil;
import com.tech.project.talkmate_ai.service.PaymentProcessor;
import com.tech.project.talkmate_ai.service.SubscriptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class StripePaymentProcessor implements PaymentProcessor {

    private final AuthUtil authUtil;
    private final PlanRepository planRepository;
    private final UserRepository userRepository;
    private final SubscriptionService subscriptionService;

    @Value("${stripe.api.secret}")
    private String stripeSecretKey;

    @Value("${client.url}")
    private String frontendUrl;

    @Override
    public CheckOutResponse createCheckoutSessionUrl(CheckOutRequest checkOutRequest) {
        Plan plan = planRepository.findById(checkOutRequest.planId()).orElseThrow(() ->
                new ResourceNotFoundException("Plan ", checkOutRequest.planId().toString()));

        Long userId = authUtil.getCurrentUserId();

        User user = getUser(userId);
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

    private User getUser(Long userId) {
        return userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("user", userId.toString()));
    }

    @Override
    public PortalResponse openCustomerPortal() {
        Long userId = authUtil.getCurrentUserId();
        User user = getUser(userId);

        String stripeCustomerId = user.getStripeCustomerId();

        if(stripeCustomerId == null || stripeCustomerId.isEmpty()){
            throw new BadRequestException("User does not have a Stripe Customer Id, User Id: "+userId);
        }
        try {
            var portalSession = com.stripe.model.billingportal.Session.create(
                    com.stripe.param.billingportal.SessionCreateParams.builder()
                            .setCustomer(stripeCustomerId)
                            .setReturnUrl(frontendUrl)
                            .build()
            );
            return new PortalResponse(
                    portalSession.getUrl()
            );
        } catch (StripeException e) {
            throw new RuntimeException(e);
        }


    }

    @Override
    public void handleWebhookEvent(String type, StripeObject stripeObject, Map<String, String> metadata) {
        log.debug("Handling stripe event:{}",type);

        switch (type){
            case "checkout.session.completed"->handleCheckoutSessionCompleted((Session) stripeObject,metadata); //one-time checkout completed
            case "customer.subscription.updated"->handleCustomerSubscriptionUpdated((Subscription) stripeObject); //when user cancels,upgrades or any updates
            case "customer.subscription.deleted"->handleCustomerSubscriptionDeleted((Subscription) stripeObject); //when subscription ends
            case "invoice.paid"->handleInvoicePaid((Invoice) stripeObject); //when invoice is paid
            case "invoice.payment_failed"->handleInvoicePaymentFailed((Invoice) stripeObject); //when invoice is not paid ,mark as PAST_DUE
            default-> log.debug("Ignoring the event :{}",type);
        }
    }

    private void handleInvoicePaymentFailed(Invoice invoice) {

        String subId = extractSubscriptionId(invoice);
        if(subId == null) return;

        subscriptionService.markSubscriptionPastDue(subId);

    }

    private void handleInvoicePaid(Invoice invoice) {

        String subId = extractSubscriptionId(invoice);
        if(subId == null) return;

        try {
            Subscription subscription = Subscription.retrieve(subId);  // Sdk calling to stripe server
            var item = subscription.getItems().getData().getFirst();
            Instant periodStart = toInstant(item.getCurrentPeriodStart());
            Instant periodEnd = toInstant(item.getCurrentPeriodEnd());

            subscriptionService.renewSubscriptionPeriod(subId,periodStart,periodEnd);
        } catch (StripeException e) {
            throw new RuntimeException(e);
        }
    }

    private String extractSubscriptionId(Invoice invoice){
        var parent = invoice.getParent();
        if(parent == null) return null;

        var subDetails = parent.getSubscriptionDetails();
        if(subDetails == null) return null;
        return subDetails.getSubscription();
    }

    private void handleCustomerSubscriptionDeleted(Subscription subscription) {
        if(subscription == null) {
            log.error("subscription object was null in inside handleCustomerSubscriptionDeleted");
            return;
        }
        subscriptionService.cancelSubscription(subscription.getId());
    }

    private void handleCustomerSubscriptionUpdated(Subscription subscription) {
        if(subscription == null) {
            log.error("subscription object was null in inside handleCustomerSubscriptionUpdated");
            return;
        }
        log.info("subscription status:{}",subscription.getStatus());
        SubscriptionStatus status = mapStripeStatusToEnum(subscription.getStatus());
        if(status == null){
            log.warn("Unknown status:{} for subscription : {}", subscription.getStatus(),subscription.getId());
            return;
        }
        SubscriptionItem item = subscription.getItems().getData().getFirst();
        Instant periodStart = toInstant(item.getCurrentPeriodStart());
        Instant periodEnd = toInstant(item.getCurrentPeriodEnd());

        Long planId = resolvePlanId(item.getPrice());

        subscriptionService.updateSubscription(
                subscription.getId(),
                status,
                periodStart,
                periodEnd,
                subscription.getCancelAtPeriodEnd(),planId
        );

    }

    private Long resolvePlanId(Price price) {
        if(price == null || price.getId() == null) return null;
        return planRepository.findByStripePriceId(price.getId())
                .map(Plan::getId)
                .orElse(null);
    }

    private Instant toInstant(Long epoch) {
        return epoch != null ? Instant.ofEpochSecond(epoch):null;
    }

    private SubscriptionStatus mapStripeStatusToEnum(String status) {
        return switch (status){
            case "active"->SubscriptionStatus.ACTIVE;
            case "trailing"-> SubscriptionStatus.TRAILING;
            case "past_due","unpaid","paused","incomplete_expired"->SubscriptionStatus.PAST_DUE;
            case "canceled"->SubscriptionStatus.CANCELED;
            case "incomplete"->SubscriptionStatus.INCOMPLETE;
            default -> {
                log.warn("Unmapped Stripe status:{}",status);
                yield null;
            }
        };
    }

    private void handleCheckoutSessionCompleted(Session session, Map<String, String> metadata) {

        if(session == null) {
            log.error("session object was null");
            return;
        }
        Long userId = Long.parseLong(metadata.get("userId"));
        Long planId = Long.parseLong(metadata.get("planId"));

        String subscriptionId = session.getSubscription();
        String customerId = session.getCustomer();

        User user = getUser(userId);
        if(user.getStripeCustomerId() == null){
            user.setStripeCustomerId(customerId);
            userRepository.save(user);
        }
        subscriptionService.activateSubscription(userId,planId,subscriptionId,customerId);
    }
}
