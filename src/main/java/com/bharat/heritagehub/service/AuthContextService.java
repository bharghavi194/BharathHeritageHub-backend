package com.bharat.heritagehub.service;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.lang.NonNull;

@Service
public class AuthContextService {

    public @NonNull Long getUserId(Authentication authentication) {
        return Long.parseLong(authentication.getName());
    }

    public boolean isAdmin(Authentication authentication) {
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if ("ROLE_ADMIN".equals(authority.getAuthority())) {
                return true;
            }
        }
        return false;
    }
}
