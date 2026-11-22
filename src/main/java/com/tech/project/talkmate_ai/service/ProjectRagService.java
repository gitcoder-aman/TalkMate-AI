package com.tech.project.talkmate_ai.service;

import org.springframework.ai.document.Document;

import java.util.List;

public interface ProjectRagService {

    void indexFile(Long projectId, String filePath, String content);

    void indexProjectFiles(Long projectId);

    void deleteFile(Long projectId, String filePath);

    void deleteProject(Long projectId);

    List<Document> searchRelevantCode(Long projectId, String query, int topK);
}
