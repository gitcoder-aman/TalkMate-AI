package com.tech.project.talkmate_ai.mapper;

import com.tech.project.talkmate_ai.dto.auth.SignupRequest;
import com.tech.project.talkmate_ai.dto.auth.UserProfileResponse;
import com.tech.project.talkmate_ai.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    User toEntity(SignupRequest signupRequest);
    UserProfileResponse toUserProfileResponse(User user);

}
