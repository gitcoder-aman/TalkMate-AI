package com.tech.project.talkmate_ai.service.impl;

import com.tech.project.talkmate_ai.dto.chat.ChatResponse;
import com.tech.project.talkmate_ai.entity.ChatMessage;
import com.tech.project.talkmate_ai.entity.ChatSession;
import com.tech.project.talkmate_ai.entity.ChatSessionId;
import com.tech.project.talkmate_ai.mapper.ChatMapper;
import com.tech.project.talkmate_ai.repository.ChatMessageRepository;
import com.tech.project.talkmate_ai.repository.ChatSessionRepository;
import com.tech.project.talkmate_ai.security.AuthUtil;
import com.tech.project.talkmate_ai.service.ChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final ChatSessionRepository chatSessionRepository;
    private final AuthUtil authUtil;
    private final ChatMapper chatMapper;

    @Override
    public List<ChatResponse> getProjectChatHistory(Long projectId) {

        Long userId = authUtil.getCurrentUserId();
        ChatSession chatSession = chatSessionRepository.getReferenceById(
                new ChatSessionId(projectId,userId)
        );
        List<ChatMessage> chatMessageList = chatMessageRepository.findByChatSession(chatSession);

        return chatMapper.fromListOfChatMessage(chatMessageList);
    }
}
