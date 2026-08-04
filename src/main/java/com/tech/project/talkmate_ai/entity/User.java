package com.tech.project.talkmate_ai.entity;


import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@FieldDefaults(level = AccessLevel.PRIVATE) // all attributes can do private
@Getter
@Setter
public class User {

    Long id;

    String email;

    String passwordHash;

    String name;

    String avatarUrl;

    Instant createdAt;

    Instant updatedAt;

    Instant deletedAt;  //soft deleted // if deletedAt has null then user not deleted otherwise user deleted

}
