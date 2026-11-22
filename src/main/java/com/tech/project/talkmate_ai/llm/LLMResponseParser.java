package com.tech.project.talkmate_ai.llm;

import com.tech.project.talkmate_ai.entity.ChatEvent;
import com.tech.project.talkmate_ai.entity.ChatMessage;
import com.tech.project.talkmate_ai.enums.ChatEventType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Component
public class LLMResponseParser {

    /**
     * Regex Breakdown:
     * Group 1: Opening Tag (<tag ...>)
     * Group 2: Tag Name (message|file|tool)
     * Group 3: Attributes part (e.g.,'path="foo"' or 'args="a,b"')
     * Group 4: Content (The stuff inside)
     * Group 5: Closing Tag(</tag>)
     */

    private static final Pattern GENERIC_TAG_PATTERN = Pattern.compile(
            "(<(message|file|tool)([^>]*)>)([\\s\\S]*?)(</\\2>)",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL
    );

    // Helper to extract specific attributes (path="..." or args="...") from Group 3
    private static final Pattern ATTRIBUTE_PATTERN = Pattern.compile(
            "(path|args)=\"([^\"]+)\""
    );

    public List<ChatEvent> parseChatEvents(String fullResponse, ChatMessage parentMessage) {
        List<ChatEvent> events = new ArrayList<>();
        int orderCounter = 1;

        Matcher matcher = GENERIC_TAG_PATTERN.matcher(fullResponse);

        while (matcher.find()) {
            String tagName = matcher.group(2).toLowerCase();
            String attributes = matcher.group(3);
            String content = matcher.group(4).trim();

            // Extract attributes map
            Map<String, String> attrMap = extractAttributes(attributes);

            ChatEvent.ChatEventBuilder builder = ChatEvent.builder()
                    .chatMessage(parentMessage)
                    .content(content) // This is your Markdown content
                    .sequenceOrder(orderCounter++);

            switch (tagName) {
                case "message" -> builder.type(ChatEventType.MESSAGE);
                case "file" -> {
                    builder.type(ChatEventType.FILE_EDIT);
                    builder.filePath(attrMap.get("path")); // Required for files
//                    builder.content(null);
                }
                case "tool" -> {
                    builder.type(ChatEventType.TOOL_LOG);
                    builder.metadata(attrMap.get("args")); // Store raw file list in metadata
                }
                default -> {
                    continue;
                }
            }

            events.add(builder.build());
        }

        // Also support tool_call function=write_file format if model outputs function syntax
        Pattern toolWritePattern = Pattern.compile(
                "<function=write_files?>[\\s\\S]*?<parameter=path>\\s*([^<]+?)\\s*</parameter>[\\s\\S]*?<parameter=content>\\s*([\\s\\S]*?)\\s*</parameter>",
                Pattern.CASE_INSENSITIVE
        );
        Matcher toolMatcher = toolWritePattern.matcher(fullResponse);
        while (toolMatcher.find()) {
            String path = toolMatcher.group(1).trim();
            String fileContent = toolMatcher.group(2).trim();
            boolean alreadyParsed = events.stream().anyMatch(e -> path.equals(e.getFilePath()));
            if (!alreadyParsed) {
                events.add(ChatEvent.builder()
                        .chatMessage(parentMessage)
                        .type(ChatEventType.FILE_EDIT)
                        .filePath(path)
                        .content(fileContent)
                        .sequenceOrder(orderCounter++)
                        .build());
            }
        }

        if (events.isEmpty() && !fullResponse.isBlank()) {
            events.add(ChatEvent.builder()
                    .chatMessage(parentMessage)
                    .type(ChatEventType.MESSAGE)
                    .content(fullResponse.trim())
                    .sequenceOrder(orderCounter++)
                    .build());
        }

        return events;
    }

    private Map<String, String> extractAttributes(String attributeString) {
        Map<String, String> attributes = new HashMap<>();
        if (attributeString == null) return attributes;

        Matcher matcher = ATTRIBUTE_PATTERN.matcher(attributeString);
        while (matcher.find()) {
            attributes.put(matcher.group(1), matcher.group(2));
        }
        return attributes;
    }
}
