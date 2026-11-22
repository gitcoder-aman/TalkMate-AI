package com.tech.project.talkmate_ai.service.impl;

import com.tech.project.talkmate_ai.entity.*;
import com.tech.project.talkmate_ai.enums.ChatEventType;
import com.tech.project.talkmate_ai.enums.MessageRole;
import com.tech.project.talkmate_ai.error.ResourceNotFoundException;
import com.tech.project.talkmate_ai.llm.LLMResponseParser;
import com.tech.project.talkmate_ai.llm.PromptUtils;
import com.tech.project.talkmate_ai.llm.advisors.FileTreeContextAdvisor;
import com.tech.project.talkmate_ai.llm.tools.CodeGenerationTools;
import com.tech.project.talkmate_ai.repository.*;
import com.tech.project.talkmate_ai.security.AuthUtil;
import com.tech.project.talkmate_ai.service.AiGenerationService;
import com.tech.project.talkmate_ai.service.ProjectFileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Pattern;

@RequiredArgsConstructor
@Slf4j
@Service
public class AiGenerationServiceImpl implements AiGenerationService {

    private final ChatClient chatClient;
    private final AuthUtil authUtil;
    private final ProjectFileService projectFileService;
    private final FileTreeContextAdvisor fileTreeContextAdvisor;
    private final LLMResponseParser llmResponseParser;
    private final ChatSessionRepository chatSessionRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final ChatEventRepository chatEventRepository;


    private static final Pattern FILE_TAG_PATTERN = Pattern.compile("<file path=\"([^\"]+)\">(.*?)</file>", Pattern.DOTALL);

    @Override
    @PreAuthorize("@security.canEditProject(#projectId)")
    public Flux<String> streamResponse(String userMessage, Long projectId) {

        Long userId = authUtil.getCurrentUserId();
        ChatSession chatSession = createChatSessionIfNotExists(projectId, userId);

        Map<String, Object> advisorParams = Map.of(
                "userId", userId,
                "projectId", projectId
        );

        StringBuilder fullResponseBuffer = new StringBuilder();

        CodeGenerationTools codeGenerationTools = new CodeGenerationTools(projectFileService, projectId);

        AtomicReference<Long> startTime = new AtomicReference<>(System.currentTimeMillis());
        AtomicReference<Long> endTime = new AtomicReference<>(0L);

        List<Message> conversationMessages = new ArrayList<>();
        try {
            List<ChatMessage> pastMessages = chatMessageRepository.findByChatSession(chatSession);
            int startIdx = Math.max(0, pastMessages.size() - 6);
            for (int i = startIdx; i < pastMessages.size(); i++) {
                ChatMessage m = pastMessages.get(i);
                if (m.getRole() == MessageRole.USER) {
                    conversationMessages.add(new UserMessage(m.getContent()));
                } else if (m.getRole() == MessageRole.ASSISTANT) {
                    String content = m.getContent();
                    if (content != null) {
                        if (content.length() > 800) {
                            content = content.substring(0, 800) + "\n...[truncated]";
                        }
                        conversationMessages.add(new AssistantMessage(content));
                    }
                }
            }
        } catch (Exception ex) {
            log.warn("Could not load past chat messages for project {}: {}", projectId, ex.getMessage());
        }
        conversationMessages.add(new UserMessage(userMessage));

        return chatClient.prompt()
                .system(PromptUtils.CODE_GENERATION_SYSTEM_PROMPT)
                .messages(conversationMessages)
                .advisors(
                        advisorSpec -> {
                            advisorSpec.params(advisorParams);
                            advisorSpec.advisors(fileTreeContextAdvisor);
                        }
                ).stream()
                .chatResponse()
                .doOnNext(chatResponse -> {  // Jab bhi upstream stream ek naya ChatResponse emit karti hai, doOnNext() execute hota hai.

                    String content = chatResponse.getResult() != null && chatResponse.getResult().getOutput() != null
                            ? chatResponse.getResult().getOutput().getText() : null;

                    if (content != null && !content.isEmpty()) {
                        if (endTime.get() == 0) { //first non-empty chunk received
                            endTime.set(System.currentTimeMillis());
                        }
                        fullResponseBuffer.append(content);
                    }

                }).doOnComplete(() -> {   //Jab stream successfully complete hoti hai, ye callback execute hota hai.
                    //it is running different thread for parse and saving files
                    Schedulers.boundedElastic().schedule(() -> { //parseAndSaveFiles() ko scheduler par execute karne ke liye submit karta hai. Callback task complete hone ka wait nahi karta.
                        try {
                            long duration = endTime.get() > 0 ? (endTime.get() - startTime.get()) / 1000 : 0;
                            finalizeChats(userMessage, chatSession, fullResponseBuffer.toString(), duration);
                        } catch (Exception e) {
                            log.error("Error finalizing chat for project id: {}", projectId, e);
                        }
                    });
                }).doOnError(error -> {  //Agar upstream stream mein error aata hai, to ye callback error ko log karta hai.
                    log.error("Error during streaming for project id :{}", projectId, error);
                }).map(response -> {
                    if (response.getResult() != null && response.getResult().getOutput() != null) {
                        String text = response.getResult().getOutput().getText();
                        return text != null ? text : "";
                    }
                    return "";
                }).filter(text -> !text.isEmpty())
                .onErrorResume(error -> {
                    log.error("Error during streaming for project id {}: {}", projectId, error.getMessage(), error);
                    String msg = error.getMessage();
                    Throwable cause = error.getCause();
                    String fullErr = (msg != null ? msg : "") + " " + (cause != null ? cause.getMessage() : "");
                    if (fullErr.contains("402") || fullErr.contains("prepayment credits") || fullErr.contains("credits are depleted")) {
                        msg = "⚠️ Google Gemini Prepay Credits Depleted: Your AI Studio project has $0 prepayment credits. Please add credits or create a key in a new project on the free tier at https://aistudio.google.com/app/apikey.";
                    } else if (fullErr.contains("429") || fullErr.contains("Rate limit")) {
                        msg = "⚠️ AI Provider Rate Limit Exceeded: Daily quota reached. Please provide an API key with active quota in talkmate-ai/.env.";
                    } else if (fullErr.contains("API key") || fullErr.contains("API_KEY_INVALID") || fullErr.contains("401") || fullErr.contains("400")) {
                        msg = "⚠️ Google Gemini API Key Invalid: Google rejected the key with 'API_KEY_INVALID'. Please provide an active Gemini API key from https://aistudio.google.com/app/apikey.";
                    } else {
                        msg = "⚠️ AI generation error: " + (msg != null ? msg : "Unknown error");
                    }
                    final String errorResponse = "<message phase=\"error\">" + msg + "</message>";
                    Schedulers.boundedElastic().schedule(() -> {
                        try {
                            finalizeChats(userMessage, chatSession, errorResponse, 0L);
                        } catch (Exception ex) {
                            log.warn("Could not record error chat message for project {}: {}", projectId, ex.getMessage());
                        }
                    });
                    return Flux.just(errorResponse);
                });
    }

    private void finalizeChats(String userMessage, ChatSession chatSession, String fullText, Long duration) {

        Long projectId = chatSession.getProject().getId();

        //save the user message
        chatMessageRepository.save(
                ChatMessage.builder()
                        .chatSession(chatSession)
                        .role(MessageRole.USER)
                        .content(userMessage)
                        .build()
        );

        ChatMessage assistantChatMessage = ChatMessage.builder()
                .role(MessageRole.ASSISTANT)
                .content(fullText)
                .chatSession(chatSession)
                .build();

        assistantChatMessage = chatMessageRepository.save(assistantChatMessage);

        List<ChatEvent> chatEventList = llmResponseParser.parseChatEvents(fullText, assistantChatMessage);

        chatEventList.addFirst(ChatEvent.builder()
                .type(ChatEventType.THOUGHT)
                .chatMessage(assistantChatMessage)
                .content("Thought for " + duration + "s")
                .sequenceOrder(0)
                .build());

        chatEventList.stream()
                .filter(e -> e.getType() == ChatEventType.FILE_EDIT)
                .forEach(e -> projectFileService.saveFile(projectId, e.getFilePath(), e.getContent()));

        chatEventRepository.saveAll(chatEventList);
    }

    private ChatSession createChatSessionIfNotExists(Long projectId, Long userId) {
        ChatSessionId chatSessionId = new ChatSessionId(projectId, userId);

        ChatSession chatSession = chatSessionRepository.findById(chatSessionId).orElse(null);
        if (chatSession == null) {
            Project project = projectRepository.findById(projectId)
                    .orElseThrow(() -> new ResourceNotFoundException("Project ", projectId.toString()));

            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User ", userId.toString()));

            chatSession = ChatSession.builder()
                    .id(chatSessionId)
                    .project(project)
                    .user(user)
                    .build();
            chatSession = chatSessionRepository.save(chatSession);
        }
        return chatSession;
    }
}
