package com.tech.project.talkmate_ai.service;

import com.tech.project.talkmate_ai.dto.member.InviteMemberRequest;
import com.tech.project.talkmate_ai.dto.member.MemberResponse;
import com.tech.project.talkmate_ai.dto.member.UpdateMemberRoleRequest;

import java.util.List;

public interface ProjectMemberService {
    List<MemberResponse> getProjectMembers(Long projectId);

    MemberResponse inviteMember(Long projectId, InviteMemberRequest inviteMemberRequest);

    MemberResponse updateMemberRole(Long projectId, Long memberId, UpdateMemberRoleRequest updateMemberRoleRequest);

    void removeProjectMember(Long projectId, Long memberId);
}
