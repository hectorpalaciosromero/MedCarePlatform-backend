package com.medico.security;

import com.medico.service.UserDetailsImpl;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class UserUtils {

    public UserDetailsImpl getCurrentUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof UserDetailsImpl) {
            return (UserDetailsImpl) principal;
        }
        return null;
    }

    public Long getCurrentUserId() {
        UserDetailsImpl currentUser = getCurrentUser();
        return currentUser != null ? currentUser.getId() : null;
    }

    public String getCurrentUsername() {
        UserDetailsImpl currentUser = getCurrentUser();
        return currentUser != null ? currentUser.getUsername() : null;
    }
    
    public boolean hasRole(String role) {
        UserDetailsImpl currentUser = getCurrentUser();
        if (currentUser != null) {
            return currentUser.getAuthorities().stream()
                .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals(role));
        }
        return false;
    }
}