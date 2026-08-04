package com.tech.project.talkmate_ai.entity;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
public class ProjectFile {

    Long id;

    String project;  //that file associated with project

    String path; //src/hooks/use-mobile.tsx

    String miniObjectKey;

    Instant createdAt;

    Instant updatedAt;

    //for auditing purpose who are created these files
    User createdBy;

    User updatedBy;
}
