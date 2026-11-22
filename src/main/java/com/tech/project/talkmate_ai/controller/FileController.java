package com.tech.project.talkmate_ai.controller;

import com.tech.project.talkmate_ai.dto.project.FileContentResponse;
import com.tech.project.talkmate_ai.dto.project.FileNode;
import com.tech.project.talkmate_ai.dto.project.FileTreeResponse;
import com.tech.project.talkmate_ai.service.ProjectFileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}/files")
@RequiredArgsConstructor
public class FileController {

    private final ProjectFileService projectFileService;

    @GetMapping
    public ResponseEntity<FileTreeResponse>getFileTree(@PathVariable Long projectId){
        return ResponseEntity.ok(projectFileService.getFileTree(projectId));
    }
    @GetMapping("/{*path}") //  /src/hooks/AppHook.jsx
    public ResponseEntity<FileContentResponse>getFile(@PathVariable Long projectId, @PathVariable String path){
        return ResponseEntity.ok(projectFileService.getFileContent(projectId,path));
    }

    @PutMapping("/{*path}")
    public ResponseEntity<Void> saveFile(
            @PathVariable Long projectId,
            @PathVariable String path,
            @RequestBody String content
    ) {
        projectFileService.saveFile(projectId, path, content);
        return ResponseEntity.ok().build();
    }


}
