package com.tech.project.talkmate_ai.service;

import com.tech.project.talkmate_ai.dto.project.ProjectRequest;
import com.tech.project.talkmate_ai.dto.project.ProjectResponse;
import com.tech.project.talkmate_ai.dto.project.ProjectSummaryResponse;

import java.util.List;

public interface ProjectService {
    List<ProjectSummaryResponse> getUserProjects();

    ProjectResponse getUserProjectById(Long projectId);

    ProjectResponse createProject(ProjectRequest projectRequest);

    ProjectResponse updateProject(Long projectId, ProjectRequest projectRequest);

    void softDelete(Long projectId);
}
