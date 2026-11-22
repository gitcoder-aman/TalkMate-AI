package com.tech.project.talkmate_ai.mapper;

import com.tech.project.talkmate_ai.dto.subscription.PlanResponse;
import com.tech.project.talkmate_ai.dto.subscription.SubscriptionResponse;
import com.tech.project.talkmate_ai.entity.Plan;
import com.tech.project.talkmate_ai.entity.Subscription;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SubscriptionMapper {

    SubscriptionResponse toSubscriptionResponse(Subscription subscription);

    PlanResponse toPlanResponse(Plan plan);
}
