package com.tech.project.talkmate_ai.llm.advisors;

import com.tech.project.talkmate_ai.dto.project.FileNode;
import com.tech.project.talkmate_ai.service.ProjectFileService;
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
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class FileTreeContextAdvisor implements StreamAdvisor {

    private final ProjectFileService projectFileService;

    @Override
    public Flux<ChatClientResponse> adviseStream(ChatClientRequest chatClientRequest, StreamAdvisorChain streamAdvisorChain) {
        Map<String,Object> context = chatClientRequest.context();
        Long projectId = Long.parseLong(context.getOrDefault("projectId",0).toString());
        ChatClientRequest augmentedChatClientRequest = augmentRequestWithFileTree(chatClientRequest, projectId);

        return streamAdvisorChain.nextStream(augmentedChatClientRequest);
    }

    //system prompt + file_tree + user prompt
//    private ChatClientRequest augmentRequestWithFileTree(ChatClientRequest chatClientRequest,Long projectId){
//
//        List<Message> incomingMessages = chatClientRequest.prompt().getInstructions();
//        Message systemMessage = incomingMessages.stream()
//                .filter(m -> m.getMessageType() == MessageType.SYSTEM)
//                .findFirst()
//                .orElse(null);
//
//        List<Message> userMessages = incomingMessages.stream()
//                .filter(m-> m.getMessageType() != MessageType.SYSTEM)
//                .toList();
//
//
//        List<Message>allMessages = new ArrayList<>();
//
//        List<FileNode> fileTree = projectFileService.getFileTree(projectId);
//        String fileTreeContext = "\n\n ---- FILE_TREE---- \n"+fileTree.toString();
//        allMessages.add(new SystemMessage(fileTreeContext));
//
//        // Merge original system prompt and file tree into one message
//        if (systemMessage != null) {
//            String originalSystemPrompt =
//                    systemMessage.getText();
//
//            allMessages.add(
//                    new SystemMessage(
//                            originalSystemPrompt + fileTreeContext
//                    )
//            );
//        } else {
//            allMessages.add(new SystemMessage(fileTreeContext));
//        }
//
////        //Add Original system message
////        if(systemMessage != null){
////            allMessages.add(systemMessage);
////        }
//
//
//
//        allMessages.addAll(userMessages);
//        return chatClientRequest
//                .mutate()
//                .prompt(new Prompt(allMessages,chatClientRequest.prompt().getOptions()))
//                .build();
//    }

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
                projectFileService.getFileTree(projectId);

        String fileTreeContext =
                "\n\n--- PROJECT FILE TREE ---\n"
                        + fileTree
                        + "\n--- END PROJECT FILE TREE ---\n";

        List<Message> allMessages = new ArrayList<>();

        // Merge original system prompt and file tree into one message
        if (systemMessage != null) {
            String originalSystemPrompt =
                    systemMessage.getText();

            allMessages.add(
                    new SystemMessage(
                            originalSystemPrompt + fileTreeContext
                    )
            );
        } else {
            allMessages.add(new SystemMessage(fileTreeContext));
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
