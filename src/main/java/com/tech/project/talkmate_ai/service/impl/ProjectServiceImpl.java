package com.tech.project.talkmate_ai.service.impl;

import com.tech.project.talkmate_ai.dto.project.ProjectRequest;
import com.tech.project.talkmate_ai.dto.project.ProjectResponse;
import com.tech.project.talkmate_ai.dto.project.ProjectSummaryResponse;
import com.tech.project.talkmate_ai.entity.Project;
import com.tech.project.talkmate_ai.entity.ProjectMember;
import com.tech.project.talkmate_ai.entity.ProjectMemberId;
import com.tech.project.talkmate_ai.entity.User;
import com.tech.project.talkmate_ai.enums.ProjectRole;
import com.tech.project.talkmate_ai.error.BadRequestException;
import com.tech.project.talkmate_ai.error.ResourceNotFoundException;
import com.tech.project.talkmate_ai.mapper.ProjectMapper;
import com.tech.project.talkmate_ai.repository.ProjectMemberRepository;
import com.tech.project.talkmate_ai.repository.ProjectRepository;
import com.tech.project.talkmate_ai.repository.UserRepository;
import com.tech.project.talkmate_ai.security.AuthUtil;
import com.tech.project.talkmate_ai.service.ProjectService;

import com.tech.project.talkmate_ai.service.ProjectRagService;
import com.tech.project.talkmate_ai.service.ProjectTemplateService;
import com.tech.project.talkmate_ai.service.SubscriptionService;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@Transactional
public class ProjectServiceImpl implements ProjectService {

    ProjectRepository projectRepository;
    UserRepository userRepository;
    ProjectMapper projectMapper;
    ProjectMemberRepository projectMemberRepository;
    AuthUtil authUtil;
    SubscriptionService subscriptionService;
    ProjectTemplateService projectTemplateService;
    ProjectRagService projectRagService;

    @Override
    public List<ProjectSummaryResponse> getUserProjects() {
        Long userId = authUtil.getCurrentUserId();
        return projectRepository.findAllAccessibleByUser(userId)
                .stream()
                .map(projectMapper::toProjectSummaryResponse)
                .collect(Collectors.toList());
    }

    @Override
    @PreAuthorize("@security.canViewProject(#projectId)")   // Spring Expression Language(SpEL)
    public ProjectResponse getUserProjectById(Long projectId) {
        Long userId = authUtil.getCurrentUserId();
        Project project = getAccessibleProjectById(projectId, userId);
        return projectMapper.toProjectResponse(project);
    }

    @Override
    public ProjectResponse createProject(ProjectRequest projectRequest) {

        //it control how many project create by user according to subscription plan
        if(!subscriptionService.canCreateNewProject()){
            throw new BadRequestException("User can not create a new project with current plan, Upgrade Plan now.");
        }
        Long userId = authUtil.getCurrentUserId();
//        User owner = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User", userId.toString()));
        User owner = userRepository.getReferenceById(userId);  //User proxy/reference

        Project project = Project.builder()
                .name(projectRequest.name())
                .isPublic(false)
                .build();
        project = projectRepository.save(project);

        ProjectMemberId projectMemberId = new ProjectMemberId(project.getId(), owner.getId());
        ProjectMember projectMember = ProjectMember.builder()
                .id(projectMemberId)
                .projectRole(ProjectRole.OWNER)
                .user(owner)
                .acceptedAt(Instant.now())
                .invitedAt(Instant.now())
                .project(project)
                .build();

        projectMemberRepository.save(projectMember);

        projectTemplateService.initializeProjectFromTemplate(project.getId());

        return projectMapper.toProjectResponse(project);
    }

    @PreAuthorize("@security.canEditProject(#projectId)")   // Spring Expression Language(SpEL)
    @Override
    public ProjectResponse updateProject(Long projectId, ProjectRequest projectRequest) {
        Long userId = authUtil.getCurrentUserId();
        Project project = getAccessibleProjectById(projectId, userId);
        project.setName(projectRequest.name());
        project = projectRepository.save(project);
        return projectMapper.toProjectResponse(project);
    }
    @PreAuthorize("@security.canDeleteProject(#projectId)")   // Spring Expression Language(SpEL)
    @Override
    public void softDelete(Long projectId) {
        Long userId = authUtil.getCurrentUserId();
        Project project = getAccessibleProjectById(projectId, userId);
        project.setDeletedAt(Instant.now());
        projectRepository.save(project);

        try {
            projectRagService.deleteProject(projectId);
        } catch (Exception e) {
            log.warn("Failed to delete vector embeddings for project {}: {}", projectId, e.getMessage());
        }
    }

    public Project getAccessibleProjectById(Long projectId, Long userId) {
        return projectRepository.findAccessibleProjectById(projectId, userId).orElseThrow(() -> new ResourceNotFoundException("Project", projectId.toString()));
    }
}
