package com.tech.project.talkmate_ai.llm.tools;

import com.tech.project.talkmate_ai.service.ProjectFileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@Slf4j
public class CodeGenerationTools {

    private final ProjectFileService projectFileService;
    private final Long projectId;

    /*
    Gemini actual source code read kar sakta hai
    Existing implementation ko dekh sakta hai
    Existing files modify karne ka better chance
    Relevant code ke basis par decisions le sakta hai
    **/
    @Tool(
            name = "read_files",
            description = "Read the content of files.Only input the file names present inside the FILE_TREE, DO NOT input any path which is not present under the FILE_TREE."
    )
    public List<String> readFiles(@ToolParam(description = "List of relative paths (e.g., ['src/App.tsx']") List<String> paths){
        List<String> result = new ArrayList<>();

        for(String path : paths){
            String cleanPath = path.startsWith("/") ? path.substring(1) : path;
            log.info("Requested file:{}",cleanPath);
            try {
                String content = projectFileService.getFileContent(projectId,cleanPath).content();
                result.add(String.format(
                        "--- START OF FILE: %s ---\n%s\n --- END OF FILE ---",
                        cleanPath,content
                ));
            } catch (Exception e) {
                log.warn("File {} not found in project {}: {}", cleanPath, projectId, e.getMessage());
                result.add(String.format(
                        "--- FILE NOT FOUND: %s ---",
                        cleanPath
                ));
            }
        }
        return result;
    }
}
