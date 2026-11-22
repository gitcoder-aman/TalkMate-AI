package com.tech.project.talkmate_ai.service.impl;

import com.tech.project.talkmate_ai.dto.subscription.PlanResponse;
import com.tech.project.talkmate_ai.mapper.SubscriptionMapper;
import com.tech.project.talkmate_ai.repository.PlanRepository;
import com.tech.project.talkmate_ai.service.PlanService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class PlanServiceImpl implements PlanService {

    private final PlanRepository planRepository;
    private final SubscriptionMapper subscriptionMapper;

    @Override
    public List<PlanResponse> getAllActivePlans() {
        return planRepository.findAll().stream()
                .filter(plan -> Boolean.TRUE.equals(plan.getActive()))
                .map(subscriptionMapper::toPlanResponse)
                .toList();
    }
}
