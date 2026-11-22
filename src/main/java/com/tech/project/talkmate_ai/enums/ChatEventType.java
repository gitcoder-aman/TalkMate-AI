package com.tech.project.talkmate_ai.enums;

public enum ChatEventType {
    THOUGHT,      //Thought for 2 secs
    MESSAGE,      //standard conversational text
    FILE_EDIT,    //code generation file
    TOOL_LOG      //"Reading file...."<tool>
}
