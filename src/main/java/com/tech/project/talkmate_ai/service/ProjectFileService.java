package com.tech.project.talkmate_ai.service;

import com.tech.project.talkmate_ai.dto.project.FileContentResponse;
import com.tech.project.talkmate_ai.dto.project.FileNode;
import com.tech.project.talkmate_ai.dto.project.FileTreeResponse;

import java.util.List;

public interface ProjectFileService {
    FileTreeResponse getFileTree(Long projectId);

    FileContentResponse getFileContent(Long projectId, String path);

    void saveFile(Long projectId, String filePath, String fileContent);
}
