package com.tech.project.talkmate_ai.mapper;

import com.tech.project.talkmate_ai.dto.project.FileNode;
import com.tech.project.talkmate_ai.entity.ProjectFile;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProjectFileMapper {

    List<FileNode> toListOfFileNode(List<ProjectFile> projectFileList);
}
