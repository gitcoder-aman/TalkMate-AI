package com.tech.project.talkmate_ai.service.impl;

import com.tech.project.talkmate_ai.dto.project.ProjectRequest;
import com.tech.project.talkmate_ai.dto.project.ProjectResponse;
import com.tech.project.talkmate_ai.dto.project.ProjectSummaryResponse;
import com.tech.project.talkmate_ai.service.ProjectService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProjectServiceImpl implements ProjectService {
    @Override
    public List<ProjectSummaryResponse> getUserProjects(Long userId) {
        return List.of();
    }

    @Override
    public ProjectResponse getUserProjectById(Long id, Long userId) {
        return null;
    }

    @Override
    public ProjectResponse createProject(ProjectRequest projectRequest, Long userId) {
        return null;
    }

    @Override
    public ProjectResponse updateProject(Long id, ProjectRequest projectRequest, Long userId) {
        return null;
    }

    @Override
    public void softDelete(Long id, Long userId) {

    }
}
