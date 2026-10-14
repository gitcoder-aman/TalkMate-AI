package com.tech.project.talkmate_ai.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@Entity
@Table(name = "chat_sessions")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatSession {

    @EmbeddedId
    ChatSessionId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("projectId")
    @JoinColumn(name = "project_id", updatable = false, nullable = false)
    Project project;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("userId")
    @JoinColumn(name = "user_id", updatable = false, nullable = false)
    User user;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    Instant createAt;

    @UpdateTimestamp
    Instant updatedAt;

    Instant deleteAt;
}
