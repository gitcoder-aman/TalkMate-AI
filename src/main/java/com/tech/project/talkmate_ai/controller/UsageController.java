package com.tech.project.talkmate_ai.controller;

import com.tech.project.talkmate_ai.dto.subscription.PlanLimitsResponse;
import com.tech.project.talkmate_ai.dto.subscription.UsageTodayResponse;
import com.tech.project.talkmate_ai.security.AuthUtil;
import com.tech.project.talkmate_ai.service.UsageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usage")
@RequiredArgsConstructor
public class UsageController {

    private final UsageService usageService;
    private final AuthUtil authUtil;

    @GetMapping("/today")
    public ResponseEntity<UsageTodayResponse>getTodayUsage(){
        Long userId = authUtil.getCurrentUserId();
        return ResponseEntity.ok(usageService.getTodayUsageOfUser(userId));
    }
    @GetMapping("/limits")
    public ResponseEntity<PlanLimitsResponse>getPlanLimits(){
        Long userId = authUtil.getCurrentUserId();
        return ResponseEntity.ok(usageService.getCurrentSubscriptionLimitsOfUser(userId));
    }

}
