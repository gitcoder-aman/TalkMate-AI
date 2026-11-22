package com.tech.project.talkmate_ai.service.impl;

import com.tech.project.talkmate_ai.dto.project.FileContentResponse;
import com.tech.project.talkmate_ai.dto.project.FileNode;
import com.tech.project.talkmate_ai.dto.project.FileTreeResponse;
import com.tech.project.talkmate_ai.entity.Project;
import com.tech.project.talkmate_ai.entity.ProjectFile;
import com.tech.project.talkmate_ai.error.ResourceNotFoundException;
import com.tech.project.talkmate_ai.mapper.ProjectFileMapper;
import com.tech.project.talkmate_ai.repository.ProjectFileRepository;
import com.tech.project.talkmate_ai.repository.ProjectRepository;
import com.tech.project.talkmate_ai.service.ProjectFileService;
import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProjectFileServiceImpl implements ProjectFileService {

    private final ProjectRepository projectRepository;
    private final ProjectFileRepository projectFileRepository;
    private final MinioClient minioClient;
    private final ProjectFileMapper projectFileMapper;
    private final com.tech.project.talkmate_ai.service.ProjectRagService projectRagService;

    @Value("${minio.project-bucket}")
    private String projectBucket;
    private static final String BUCKET_NAME = "projects";

    @Override
    public FileTreeResponse getFileTree(Long projectId) {

        List<ProjectFile> projectFileList = projectFileRepository.findByProjectId(projectId);
        List<FileNode> listOfFileNode = projectFileMapper.toListOfFileNode(projectFileList);
        return new FileTreeResponse(listOfFileNode);
    }

    @Override
    public FileContentResponse getFileContent(Long projectId, String path) {
        String cleanPath = path.startsWith("/") ? path.substring(1) : path;
        String objectName = projectId + "/" + cleanPath;
        try(
                InputStream is = minioClient.getObject(
                        GetObjectArgs.builder()
                                .bucket(projectBucket)
                                .object(objectName)
                                .build())){
            String content = new String(is.readAllBytes(),StandardCharsets.UTF_8);
            return new FileContentResponse(cleanPath,content);

        }catch (Exception e){
            log.error("Failed to read file :{}/{}",projectId,cleanPath,e);
            throw new RuntimeException("Failed to read file content",e);
        }
    }

    @Override
    public void saveFile(Long projectId, String filePath, String fileContent) {

        Project project = projectRepository.findById(projectId).orElseThrow(()-> new ResourceNotFoundException("Project",projectId.toString()));
        String cleanPath = filePath.startsWith("/") ? filePath.substring(1) : filePath;
        String objectKey = projectId + "/" + cleanPath;

        try {

            //saving the file content
            byte[] contentBytes = fileContent.getBytes(StandardCharsets.UTF_8); //any kind of file convert into byte array (text or images)
            InputStream inputStream = new ByteArrayInputStream(contentBytes);
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(projectBucket)
                            .object(objectKey)
                            .stream(inputStream,contentBytes.length,-1)
                            .contentType(determineContentType(filePath))
                            .build()
            );

            //saving the metadata
            //if project is exist then just update some value
            ProjectFile file = projectFileRepository.findByProjectIdAndPath(projectId,cleanPath)
                    .orElseGet(()->ProjectFile.builder()
                            .project(project)
                            .path(cleanPath)
                            .miniObjectKey(objectKey)
                            .createdAt(Instant.now())
                            .build());

            file.setUpdatedAt(Instant.now());
            projectFileRepository.save(file);
            log.info("Saved file:{}",objectKey);

            // Index in vector store for RAG
            try {
                projectRagService.indexFile(projectId, cleanPath, fileContent);
            } catch (Exception re) {
                log.warn("Non-critical: RAG indexing failed for {}: {}", cleanPath, re.getMessage());
            }
        } catch (Exception e) {
            log.error("Failed to save file:{}/{}",projectId,cleanPath,e);
            throw new RuntimeException("File save failed.",e);
        }

    }

    private String determineContentType(String path){
        String type = URLConnection.guessContentTypeFromName(path);
        if(type!=null) return type;

        if(path.endsWith(".jsx") || path.endsWith(".ts") || path.endsWith(".tsx")) return "text/javascript";
        if(path.endsWith(".json")) return "application/json";
        if(path.endsWith(".css")) return "text/css";

        return "text/plain";
    }
}
