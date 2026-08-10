package com.tech.project.talkmate_ai.service;

import com.tech.project.talkmate_ai.dto.subscription.PlanResponse;

import java.util.List;

public interface PlanService {
    List<PlanResponse> getAllActivePlans();

}
