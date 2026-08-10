package com.tech.project.talkmate_ai.service;

import com.tech.project.talkmate_ai.dto.project.ProjectRequest;
import com.tech.project.talkmate_ai.dto.project.ProjectResponse;
import com.tech.project.talkmate_ai.dto.project.ProjectSummaryResponse;

import java.util.List;

public interface ProjectService {
    List<ProjectSummaryResponse> getUserProjects(Long userId);

    ProjectResponse getUserProjectById(Long id, Long userId);

    ProjectResponse createProject(ProjectRequest projectRequest, Long userId);

    ProjectResponse updateProject(Long id, ProjectRequest projectRequest, Long userId);

    void softDelete(Long id, Long userId);
}
