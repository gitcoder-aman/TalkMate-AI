package com.tech.project.talkmate_ai.security;

import org.springframework.security.core.GrantedAuthority;

import java.util.List;

public record JwtUserPrinciple(
        Long userId,
        String username,
        List<GrantedAuthority> authorities
) {
}
