package com.tech.project.talkmate_ai.repository;

import com.tech.project.talkmate_ai.entity.ProjectMember;
import com.tech.project.talkmate_ai.entity.ProjectMemberId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjectMemberRepository extends JpaRepository<ProjectMember, ProjectMemberId> {

    List<ProjectMember>findByIdProjectId(Long projectId);
}
