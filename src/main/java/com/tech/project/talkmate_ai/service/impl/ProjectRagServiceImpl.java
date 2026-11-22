package com.tech.project.talkmate_ai.service.impl;

import com.tech.project.talkmate_ai.entity.ProjectFile;
import com.tech.project.talkmate_ai.repository.ProjectFileRepository;
import com.tech.project.talkmate_ai.service.ProjectFileService;
import com.tech.project.talkmate_ai.service.ProjectRagService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProjectRagServiceImpl implements ProjectRagService {

    private final VectorStore vectorStore;
    private final JdbcTemplate jdbcTemplate;
    private final ProjectFileRepository projectFileRepository;

    private static final Set<String> INDEXABLE_EXTENSIONS = Set.of(
            "js", "jsx", "ts", "tsx", "css", "html", "json", "md", "java", "py", "sql", "xml", "yaml", "yml"
    );

    private static final Set<String> IGNORED_FILES = Set.of(
            "package-lock.json", "yarn.lock", "pnpm-lock.yaml", ".DS_Store"
    );

    private static final int CHUNK_SIZE = 1200;
    private static final int CHUNK_OVERLAP = 200;

    @Override
    public void indexFile(Long projectId, String filePath, String content) {
        if (!isIndexable(filePath, content)) {
            return;
        }

        try {
            // Remove previous chunks for this file
            deleteFile(projectId, filePath);

            List<String> textChunks = chunkText(content, CHUNK_SIZE, CHUNK_OVERLAP);
            if (textChunks.isEmpty()) {
                return;
            }

            List<Document> documents = new ArrayList<>();
            int total = textChunks.size();
            for (int i = 0; i < total; i++) {
                String chunk = textChunks.get(i);
                Map<String, Object> metadata = new HashMap<>();
                metadata.put("projectId", projectId);
                metadata.put("filePath", filePath);
                metadata.put("chunkIndex", i);
                metadata.put("totalChunks", total);

                String formatted = String.format("// File: %s (Chunk %d/%d)\n%s", filePath, i + 1, total, chunk);
                documents.add(new Document(formatted, metadata));
            }

            vectorStore.add(documents);
            log.info("Indexed {} chunks for project {} file {}", documents.size(), projectId, filePath);
        } catch (Exception e) {
            log.warn("Failed to index file {} for project {}: {}", filePath, projectId, e.getMessage());
        }
    }

    @Override
    @Async
    public void indexProjectFiles(Long projectId) {
        log.info("Starting background indexing for project {}", projectId);
        List<ProjectFile> files = projectFileRepository.findByProjectId(projectId);
        for (ProjectFile file : files) {
            // Note: Each file will be indexed when saved or accessed
            log.debug("Found project file {} for project {}", file.getPath(), projectId);
        }
    }

    @Override
    public void deleteFile(Long projectId, String filePath) {
        try {
            int deleted = jdbcTemplate.update(
                    "DELETE FROM vector_store WHERE (metadata->>'projectId') = ? AND (metadata->>'filePath') = ?",
                    String.valueOf(projectId), filePath
            );
            if (deleted > 0) {
                log.info("Deleted {} chunks for project {} file {}", deleted, projectId, filePath);
            }
        } catch (Exception e) {
            log.warn("Failed to delete chunks for project {} file {}: {}", projectId, filePath, e.getMessage());
        }
    }

    @Override
    public void deleteProject(Long projectId) {
        try {
            int deleted = jdbcTemplate.update(
                    "DELETE FROM vector_store WHERE (metadata->>'projectId') = ?",
                    String.valueOf(projectId)
            );
            log.info("Deleted {} chunks for project {}", deleted, projectId);
        } catch (Exception e) {
            log.warn("Failed to delete all chunks for project {}: {}", projectId, e.getMessage());
        }
    }

    @Override
    public List<Document> searchRelevantCode(Long projectId, String query, int topK) {
        if (query == null || query.isBlank()) {
            return List.of();
        }

        try {
            SearchRequest searchRequest = SearchRequest.builder()
                    .query(query)
                    .topK(Math.max(1, topK))
                    .similarityThreshold(0.3)
                    .filterExpression("projectId == " + projectId)
                    .build();

            List<Document> results = vectorStore.similaritySearch(searchRequest);
            log.info("RAG search for project {} returned {} relevant chunks", projectId, results.size());
            return results;
        } catch (Exception e) {
            log.warn("RAG search failed for project {}: {}", projectId, e.getMessage());
            return List.of();
        }
    }

    private boolean isIndexable(String path, String content) {
        if (path == null || content == null || content.isBlank()) {
            return false;
        }
        String fileName = path.contains("/") ? path.substring(path.lastIndexOf('/') + 1) : path;
        if (IGNORED_FILES.contains(fileName) || fileName.startsWith(".")) {
            return false;
        }
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex == -1 || dotIndex == fileName.length() - 1) {
            return false;
        }
        String ext = fileName.substring(dotIndex + 1).toLowerCase();
        return INDEXABLE_EXTENSIONS.contains(ext);
    }

    private List<String> chunkText(String text, int chunkSize, int overlap) {
        List<String> chunks = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return chunks;
        }

        if (text.length() <= chunkSize) {
            chunks.add(text);
            return chunks;
        }

        int start = 0;
        int len = text.length();
        while (start < len) {
            int end = Math.min(start + chunkSize, len);
            // Try to break at a newline if possible
            if (end < len) {
                int nextNewline = text.indexOf('\n', end - 50);
                if (nextNewline > start && nextNewline <= end + 50 && nextNewline < len) {
                    end = nextNewline;
                }
            }
            chunks.add(text.substring(start, end).trim());
            if (end >= len) {
                break;
            }
            start = Math.max(start + 1, end - overlap);
        }
        return chunks;
    }
}
