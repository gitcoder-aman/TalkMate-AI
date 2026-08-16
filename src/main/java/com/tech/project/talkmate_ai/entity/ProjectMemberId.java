package com.tech.project.talkmate_ai.entity;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable   // @Embeddable ka simple meaning: Is class ko alag table mat banao. Iske fields ko kisi doosri entity ke table mein columns ke form mein use karo.
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ProjectMemberId {

    Long projectId;
    Long userId;
}
