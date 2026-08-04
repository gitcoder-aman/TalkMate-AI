package com.tech.project.talkmate_ai.entity;

import com.tech.project.talkmate_ai.enums.PreviewStatus;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
public class Preview {

    Long id;

    Project project;

    //for kubernetes
    String namespace;  // for isolation provide
    String podName;  //smallest unit that control by kubernetes
    String previewUrl; // where application would be discoverable where it running in the pod

    PreviewStatus previewStatus;

    Instant startedAt;

    Instant terminatedAt;

    Instant createdAt;

}
