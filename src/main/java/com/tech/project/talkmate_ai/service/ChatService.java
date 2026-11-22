package com.tech.project.talkmate_ai.service;


import com.tech.project.talkmate_ai.dto.chat.ChatResponse;

import java.util.List;

public interface ChatService {

    List<ChatResponse> getProjectChatHistory(Long projectId);
}
