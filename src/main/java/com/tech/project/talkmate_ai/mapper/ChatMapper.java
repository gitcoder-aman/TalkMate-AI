package com.tech.project.talkmate_ai.mapper;

import com.tech.project.talkmate_ai.dto.chat.ChatResponse;
import com.tech.project.talkmate_ai.entity.ChatMessage;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ChatMapper {
    List<ChatResponse> fromListOfChatMessage(List<ChatMessage>chatMessageList);
}
