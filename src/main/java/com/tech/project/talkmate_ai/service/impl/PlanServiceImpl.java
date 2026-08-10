package com.tech.project.talkmate_ai.service.impl;

import com.tech.project.talkmate_ai.dto.subscription.PlanResponse;
import com.tech.project.talkmate_ai.service.PlanService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class PlanServiceImpl implements PlanService {
    @Override
    public List<PlanResponse> getAllActivePlans() {
        return List.of();
    }
}
