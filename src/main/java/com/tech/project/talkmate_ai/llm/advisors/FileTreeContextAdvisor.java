package com.tech.project.talkmate_ai.llm.advisors;

import com.tech.project.talkmate_ai.dto.project.FileNode;
import com.tech.project.talkmate_ai.service.ProjectFileService;
import com.tech.project.talkmate_ai.service.ProjectRagService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisor;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisorChain;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class FileTreeContextAdvisor implements StreamAdvisor {

    private final ProjectFileService projectFileService;
    private final ProjectRagService projectRagService;

    @Override
    public Flux<ChatClientResponse> adviseStream(ChatClientRequest chatClientRequest, StreamAdvisorChain streamAdvisorChain) {
        Map<String,Object> context = chatClientRequest.context();
        Long projectId = Long.parseLong(context.getOrDefault("projectId",0).toString());
        ChatClientRequest augmentedChatClientRequest = augmentRequestWithFileTree(chatClientRequest, projectId);

        return streamAdvisorChain.nextStream(augmentedChatClientRequest);
    }

    private ChatClientRequest augmentRequestWithFileTree(
            ChatClientRequest chatClientRequest,
            Long projectId) {

        List<Message> incomingMessages =
                chatClientRequest.prompt().getInstructions();

        Message systemMessage = incomingMessages.stream()
                .filter(m -> m.getMessageType() == MessageType.SYSTEM)
                .findFirst()
                .orElse(null);

        List<Message> userMessages = incomingMessages.stream()
                .filter(m -> m.getMessageType() != MessageType.SYSTEM)
                .toList();

        List<FileNode> fileTree =
                projectFileService.getFileTree(projectId).fileNodeList();

        StringBuilder filesContext = new StringBuilder();
        filesContext.append("\n\n--- PROJECT FILE TREE ---\n")
                .append(fileTree)
                .append("\n--- END PROJECT FILE TREE ---\n\n");

        filesContext.append("--- CURRENT PROJECT SOURCE FILES ---\n");
        Set<String> alreadyIncluded = new HashSet<>();
        String userQuery = userMessages.isEmpty() ? "" : userMessages.get(userMessages.size() - 1).getText().toLowerCase();

        if (fileTree != null) {
            for (FileNode node : fileTree) {
                String path = node.path();
                if (path == null) continue;
                String lowerPath = path.toLowerCase();
                String fileName = path.contains("/") ? path.substring(path.lastIndexOf('/') + 1).toLowerCase() : lowerPath;

                boolean shouldInclude = path.equals("src/App.jsx") || path.equals("src/App.tsx")
                        || path.equals("src/index.css") || path.equals("package.json")
                        || (!userQuery.isEmpty() && (userQuery.contains(fileName) || (!fileName.equals("index.js") && userQuery.contains(fileName.replaceAll("\\.[^.]+$", "")))));

                if (shouldInclude && !alreadyIncluded.contains(path)) {
                    alreadyIncluded.add(path);
                    try {
                        String content = projectFileService.getFileContent(projectId, path).content();
                        if (content != null && content.length() < 20000) {
                            filesContext.append(String.format("--- START OF FILE: %s ---\n%s\n--- END OF FILE ---\n\n", path, content));
                        }
                    } catch (Exception e) {
                        log.warn("Could not read file {} for project {}: {}", path, projectId, e.getMessage());
                    }
                }
            }
        }
        filesContext.append("--- END CURRENT PROJECT SOURCE FILES ---\n");

        // RAG Semantic Vector Search
        if (!userQuery.isBlank()) {
            try {
                List<Document> relevantChunks = projectRagService.searchRelevantCode(projectId, userQuery, 3);
                if (relevantChunks != null && !relevantChunks.isEmpty()) {
                    filesContext.append("\n--- RELEVANT CODE CHUNKS (SEMANTIC SEARCH / RAG) ---\n");
                    for (Document doc : relevantChunks) {
                        filesContext.append(doc.getText()).append("\n\n");
                    }
                    filesContext.append("--- END RELEVANT CODE CHUNKS ---\n\n");
                }
            } catch (Exception re) {
                log.warn("RAG retrieval skipped for project {}: {}", projectId, re.getMessage());
            }
        }

        List<Message> allMessages = new ArrayList<>();

        // Merge original system prompt and file tree into one message
        if (systemMessage != null) {
            String originalSystemPrompt =
                    systemMessage.getText();

            allMessages.add(
                    new SystemMessage(
                            originalSystemPrompt + filesContext.toString()
                    )
            );
        } else {
            allMessages.add(new SystemMessage(filesContext.toString()));
        }

        // Preserve user messages
        allMessages.addAll(userMessages);

        return chatClientRequest
                .mutate()
                .prompt(new Prompt(
                        allMessages,
                        chatClientRequest.prompt().getOptions()
                ))
                .build();
    }

    @Override
    public String getName() {
        return "FileTreeContextAdvisor";
    }

    @Override
    public int getOrder() {
        return 0;
    }
}
