package com.tech.project.talkmate_ai.controller;

import com.tech.project.talkmate_ai.dto.member.InviteMemberRequest;
import com.tech.project.talkmate_ai.dto.member.MemberResponse;
import com.tech.project.talkmate_ai.dto.member.UpdateMemberRoleRequest;
import com.tech.project.talkmate_ai.service.ProjectMemberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}/members")
@RequiredArgsConstructor
public class ProjectMemberController {

    private final ProjectMemberService projectMemberService;

    @GetMapping
    public ResponseEntity<List<MemberResponse>>getProjectMembers(@PathVariable Long projectId){
        return ResponseEntity.ok(projectMemberService.getProjectMembers(projectId));
    }
    @PostMapping()
    public ResponseEntity<MemberResponse>inviteMember(@PathVariable Long projectId,@RequestBody @Valid InviteMemberRequest inviteMemberRequest){
        return ResponseEntity.status(HttpStatus.CREATED).body(projectMemberService.inviteMember(projectId,inviteMemberRequest));
    }
    @PatchMapping("/{memberId}")
    public ResponseEntity<MemberResponse>updateMemberRole(@PathVariable Long projectId,@PathVariable Long memberId,@RequestBody @Valid UpdateMemberRoleRequest updateMemberRoleRequest){
        return ResponseEntity.ok(projectMemberService.updateMemberRole(projectId,memberId,updateMemberRoleRequest));
    }
    @DeleteMapping("/{memberId}")
    public ResponseEntity<Void>removeProjectMember(@PathVariable Long projectId,@PathVariable Long memberId){
        projectMemberService.removeProjectMember(projectId,memberId);
        return ResponseEntity.noContent().build();
    }
}
