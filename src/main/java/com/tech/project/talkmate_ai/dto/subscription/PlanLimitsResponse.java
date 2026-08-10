package com.tech.project.talkmate_ai.dto.subscription;

public record PlanLimitsResponse(
        String planName,
        int maxTokenPerDay,
        int maxProject,
        boolean unlimitedAi
) {
}
