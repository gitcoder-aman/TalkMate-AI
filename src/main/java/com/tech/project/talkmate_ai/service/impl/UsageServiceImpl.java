package com.tech.project.talkmate_ai.service.impl;

import com.tech.project.talkmate_ai.dto.subscription.PlanLimitsResponse;
import com.tech.project.talkmate_ai.dto.subscription.UsageTodayResponse;
import com.tech.project.talkmate_ai.entity.Plan;
import com.tech.project.talkmate_ai.entity.Subscription;
import com.tech.project.talkmate_ai.enums.SubscriptionStatus;
import com.tech.project.talkmate_ai.repository.SubscriptionRepository;
import com.tech.project.talkmate_ai.service.UsageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Set;

@Service
@Slf4j
@RequiredArgsConstructor
public class UsageServiceImpl implements UsageService {

    private final SubscriptionRepository subscriptionRepository;

    @Override
    public UsageTodayResponse getTodayUsageOfUser(Long userId) {
        Optional<Subscription> subOpt = subscriptionRepository.findByUserIdAndStatusIn(userId, Set.of(
                SubscriptionStatus.ACTIVE,
                SubscriptionStatus.PAST_DUE,
                SubscriptionStatus.TRAILING
        ));

        int tokenLimit = 50000;
        int previewLimit = 5;

        if (subOpt.isPresent() && subOpt.get().getPlan() != null) {
            Plan plan = subOpt.get().getPlan();
            if (plan.getMaxTokensPerDay() != null) tokenLimit = plan.getMaxTokensPerDay();
            if (plan.getMaxPreviews() != null) previewLimit = plan.getMaxPreviews();
        }

        return new UsageTodayResponse(0, tokenLimit, 0, previewLimit);
    }

    @Override
    public PlanLimitsResponse getCurrentSubscriptionLimitsOfUser(Long userId) {
        Optional<Subscription> subOpt = subscriptionRepository.findByUserIdAndStatusIn(userId, Set.of(
                SubscriptionStatus.ACTIVE,
                SubscriptionStatus.PAST_DUE,
                SubscriptionStatus.TRAILING
        ));

        if (subOpt.isPresent() && subOpt.get().getPlan() != null) {
            Plan plan = subOpt.get().getPlan();
            int maxProjects = 100;
            try {
                if (plan.getMaxProjects() != null) {
                    maxProjects = Integer.parseInt(plan.getMaxProjects());
                }
            } catch (NumberFormatException ignored) {}

            return new PlanLimitsResponse(
                    plan.getName() != null ? plan.getName() : "PRO",
                    plan.getMaxTokensPerDay() != null ? plan.getMaxTokensPerDay() : 100000,
                    maxProjects,
                    Boolean.TRUE.equals(plan.getUnlimitedAi())
            );
        }

        return new PlanLimitsResponse("FREE", 50000, 100, false);
    }
}
