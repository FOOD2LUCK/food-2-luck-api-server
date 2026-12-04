package com.example.food2luck.common.web;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;

public final class CurrentUser {

    private CurrentUser() {}

    /** The logged-in user's id, or null for a guest. */
    public static Long idOrNull(Authentication authentication) {
        if (authentication == null
                || authentication instanceof AnonymousAuthenticationToken
                || !(authentication.getPrincipal() instanceof Long id)) {
            return null;
        }
        return id;
    }

    /** The logged-in user's id; fails with 401 for a guest. */
    public static Long id(Authentication authentication) {
        Long id = idOrNull(authentication);
        if (id == null) {
            throw new UnauthorizedException("로그인이 필요합니다.");
        }
        return id;
    }
}
