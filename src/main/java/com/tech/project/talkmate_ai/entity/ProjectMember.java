package com.tech.project.talkmate_ai.entity;

import com.tech.project.talkmate_ai.enums.ProjectRole;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "project_members")
public class ProjectMember {

    //@EmbeddedId ka meaning:
    //ProjectMemberId ke andar jo fields hain, unko milakar ProjectMember ka primary key banao.
    @EmbeddedId        //make primary key with the help of composite key (userId,projectId)
    ProjectMemberId id;

    // in mapping we are not created are another table for join because all attributes can not be put in many to many table
    @ManyToOne
    //@MapsId("projectId") ka simple meaning:
    //Project relationship ke liye jo foreign key use ho rahi hai, wahi ProjectMemberId.projectId ka part bhi hai.
    @MapsId("projectId")
    Project project;

    @ManyToOne
    @MapsId("userId")
    User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    ProjectRole projectRole;

    Instant invitedAt;

    Instant acceptedAt;

}
