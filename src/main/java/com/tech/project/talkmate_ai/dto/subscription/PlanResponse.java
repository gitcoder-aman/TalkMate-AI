package com.tech.project.talkmate_ai.dto.subscription;

public record PlanResponse(
        Long id,
        String name,

        String maxProjects,

        Integer maxTokensPerDay,

        Boolean unlimitedAi, //unlimited access to LLM, ignore maxTokenPerDay if true

        String price //plan active or not
) {
}
