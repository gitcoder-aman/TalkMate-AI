package com.tech.project.talkmate_ai.service.impl;

import com.tech.project.talkmate_ai.entity.Project;
import com.tech.project.talkmate_ai.entity.ProjectFile;
import com.tech.project.talkmate_ai.error.ResourceNotFoundException;
import com.tech.project.talkmate_ai.repository.ProjectFileRepository;
import com.tech.project.talkmate_ai.repository.ProjectRepository;
import com.tech.project.talkmate_ai.service.ProjectTemplateService;
import io.minio.*;
import io.minio.messages.Item;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProjectTemplateServiceImpl implements ProjectTemplateService {

    private final MinioClient minioClient;
    private final ProjectFileRepository projectFileRepository;
    private final ProjectRepository projectRepository;

    private static final String TEMPLATE_BUCKET = "starter-projects";
    private static final String TARGET_BUCKET = "projects";
    private static final String TEMPLATE_NAME = "react-vite-tailwind-daisyui-starter-main";


    @Override
    public void initializeProjectFromTemplate(Long projectId) {
        Project project = projectRepository.findById(projectId).orElseThrow(
                ()->new ResourceNotFoundException("Project",projectId.toString()));


        try {
            boolean targetExists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(TARGET_BUCKET).build());
            if (!targetExists) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(TARGET_BUCKET).build());
            }

            boolean templateExists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(TEMPLATE_BUCKET).build());
            if (!templateExists) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(TEMPLATE_BUCKET).build());
                log.warn("Template bucket {} was missing and has been created. Skipping template copying.", TEMPLATE_BUCKET);
                return;
            }

            //list of all bucket objects
            Iterable<Result<Item>> results = minioClient.listObjects(
                    ListObjectsArgs.builder()
                            .bucket(TEMPLATE_BUCKET)
                            .prefix(TEMPLATE_NAME+"/")
                            .recursive(true)
                            .build()
            );
            List<ProjectFile> filesToSave = new ArrayList<>(); // for metadata in postgres db

            //copy all file one by one from starter-main to projects bucket
            for(Result<Item> result : results){
                Item item = result.get();
                String sourceKey = item.objectName();
                String cleanPath = sourceKey.replaceFirst(TEMPLATE_NAME+"/","");
                if (cleanPath.isEmpty()) continue;
                String destKey = projectId + "/" + cleanPath;

                minioClient.copyObject(
                        CopyObjectArgs.builder()
                                .bucket(TARGET_BUCKET)
                                .object(destKey)
                                .source(
                                        CopySource.builder()
                                                .bucket(TEMPLATE_BUCKET)
                                                .object(sourceKey)
                                                .build()
                                )
                                .build()
                );
                ProjectFile pf = ProjectFile.builder()
                        .project(project)
                        .path(cleanPath)
                        .miniObjectKey(destKey)
                        .createdAt(Instant.now())
                        .updatedAt(Instant.now())
                        .build();
                filesToSave.add(pf);
            }
            if (!filesToSave.isEmpty()) {
                projectFileRepository.saveAll(filesToSave);
            }
        } catch (Exception e) {
            log.error("Failed to initialize project template for project {}", projectId, e);
            throw new RuntimeException(e);
        }
    }
}
