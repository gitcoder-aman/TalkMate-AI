package com.tech.project.talkmate_ai.controller;

import com.tech.project.talkmate_ai.dto.project.ProjectRequest;
import com.tech.project.talkmate_ai.dto.project.ProjectResponse;
import com.tech.project.talkmate_ai.dto.project.ProjectSummaryResponse;
import com.tech.project.talkmate_ai.security.AuthUtil;
import com.tech.project.talkmate_ai.service.ProjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;
    private final AuthUtil authUtil;

    @GetMapping
    public ResponseEntity<List<ProjectSummaryResponse>>getMyProject(){
        return ResponseEntity.ok(projectService.getUserProjects());
    }

    @GetMapping({"/{id}"})
    public ResponseEntity<ProjectResponse>getProjectById(@PathVariable Long id){
        Long userId = 1L;
        return ResponseEntity.ok(projectService.getUserProjectById(id));
    }

    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(@RequestBody @Valid ProjectRequest projectRequest){
        Long userId = 1L;
        return ResponseEntity.status(HttpStatus.CREATED).body(projectService.createProject(projectRequest));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ProjectResponse>updateProject(@PathVariable Long id,@RequestBody @Valid ProjectRequest projectRequest){
        Long userId = 1L;
        return ResponseEntity.ok(projectService.updateProject(id,projectRequest));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void>deleteProject(@PathVariable Long id){
        Long userId = 1L;
        projectService.softDelete(id);
        return ResponseEntity.noContent().build();
    }



}
