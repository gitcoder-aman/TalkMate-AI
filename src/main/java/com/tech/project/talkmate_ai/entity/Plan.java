package com.tech.project.talkmate_ai.entity;


import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Generated;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@Entity
public class Plan {

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    Long id;
    String name;

    @Column(unique = true)
    String stripePriceId;

    String maxProjects;

    Integer maxTokensPerDay;

    Integer maxPreviews; // max number of previous allowed per plan

    Boolean unlimitedAi; //unlimited access to LLM, ignore maxTokenPerDay if true

    Boolean active;  //plan active or not
}
