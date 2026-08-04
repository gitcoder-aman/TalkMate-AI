package com.tech.project.talkmate_ai.entity;


import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
public class Plan {

    Long id;
    String name;

    String stripePriceId;

    String maxProjects;

    Integer maxTokensPerDay;

    Integer maxPreviews; // max number of previous allowed per plan

    Boolean unlimitedAi; //unlimited access to LLM, ignore maxTokenPerDay if true

    Boolean active;  //plan active or not
}
