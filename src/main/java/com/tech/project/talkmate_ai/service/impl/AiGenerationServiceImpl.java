package com.tech.project.talkmate_ai.service.impl;

import com.tech.project.talkmate_ai.entity.ProjectFile;
import com.tech.project.talkmate_ai.llm.PromptUtils;
import com.tech.project.talkmate_ai.llm.advisors.FileTreeContextAdvisor;
import com.tech.project.talkmate_ai.llm.tools.CodeGenerationTools;
import com.tech.project.talkmate_ai.security.AuthUtil;
import com.tech.project.talkmate_ai.service.AiGenerationService;
import com.tech.project.talkmate_ai.service.ProjectFileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.actuate.endpoint.web.PathMappedEndpoints;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.HandlerMapping;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@RequiredArgsConstructor
@Slf4j
@Service
public class AiGenerationServiceImpl implements AiGenerationService {

    private final ChatClient chatClient;
    private final AuthUtil authUtil;
    private final ProjectFileService projectFileService;
    private final FileTreeContextAdvisor fileTreeContextAdvisor;


    private static final Pattern FILE_TAG_PATTERN = Pattern.compile("<file path=\"([^\"]+)\">(.*?)</file>", Pattern.DOTALL);

    @Override
    @PreAuthorize("@security.canEditProject(#projectId)")
    public Flux<String> streamResponse(String userMessage, Long projectId) {

        Long userId = authUtil.getCurrentUserId();
        createChatSessionIfNotExists(projectId, userId);

        Map<String, Object> advisorParams = Map.of(
                "userId", userId,
                "projectId", projectId
        );

        StringBuilder fullResponseBuffer = new StringBuilder();

        CodeGenerationTools codeGenerationTools = new CodeGenerationTools(projectFileService,projectId);

        return chatClient.prompt()
                .system(PromptUtils.CODE_GENERATION_SYSTEM_PROMPT)
                .user(userMessage)
                .tools(codeGenerationTools)
                .advisors(
                        advisorSpec -> {
                            advisorSpec.params(advisorParams);
                            advisorSpec.advisors(fileTreeContextAdvisor);
                        }
                ).stream()
                .chatResponse()
                .doOnNext(chatResponse -> {  // Jab bhi upstream stream ek naya ChatResponse emit karti hai, doOnNext() execute hota hai.
                    String content = Objects.requireNonNull(chatResponse.getResult()).getOutput().getText();
                    fullResponseBuffer.append(content);

                }).doOnComplete(() -> {   //Jab stream successfully complete hoti hai, ye callback execute hota hai.
                    //it is running different thread for parse and saving files
                    Schedulers.boundedElastic().schedule(() -> { //parseAndSaveFiles() ko scheduler par execute karne ke liye submit karta hai. Callback task complete hone ka wait nahi karta.
                        parseAndSaveFiles(fullResponseBuffer.toString(), projectId);
                    });
                }).doOnError(error -> {  //Agar upstream stream mein error aata hai, to ye callback error ko log karta hai.
                    log.error("Error during streaming for project id :{}", projectId);
                }).map(response -> Objects.requireNonNull(Objects.requireNonNull(response.getResult()).getOutput().getText()));
    }

    private void parseAndSaveFiles(String fullResponse, Long projectId) {

//        String dummy = """
//                <message>I'm going to read the files and generate the code </message>
//                <file path="src/App.jsx">
//                      import App from './App.jsx'
//                      ......
//                </file>
//
//                <message>I'm going to read the files and generate the code </message>
//                <file path="src/App.jsx">
//                      import App from './App.jsx'
//                      ......
//                </file>
//                """;

        Matcher matcher = FILE_TAG_PATTERN.matcher(fullResponse);
        while (matcher.find()){
            String filePath = matcher.group(1);
            String fileContent = matcher.group(2).trim();
            projectFileService.saveFile(projectId,filePath,fileContent);
        }


    }

    private void createChatSessionIfNotExists(Long projectId, Long userId) {

    }
}
