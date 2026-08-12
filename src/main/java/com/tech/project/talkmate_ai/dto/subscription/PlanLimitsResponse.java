package com.tech.project.talkmate_ai.dto.subscription;

public record PlanLimitsResponse(
        String planName,
        Integer maxTokenPerDay,
        Integer maxProject,
        boolean unlimitedAi
) {
}
