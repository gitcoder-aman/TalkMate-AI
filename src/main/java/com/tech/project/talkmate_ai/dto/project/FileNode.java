package com.tech.project.talkmate_ai.dto.project;


import org.jspecify.annotations.NonNull;

public record FileNode(
        String path
) {
    @Override
    public @NonNull String toString() {
        return path;
    }
}
