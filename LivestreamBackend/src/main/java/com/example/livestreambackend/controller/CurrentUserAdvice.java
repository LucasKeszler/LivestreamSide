package com.example.livestreambackend.controller;

import com.example.livestreambackend.security.AccountUserDetails;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Adds "currentUserName" to the model of every page, so the shared header can show
 * the logged-in user's name instead of the e-mail.
 * <p>
 * Falls back to the e-mail when the name is unknown (e.g. a blank name, or test users
 * that are not loaded through {@link com.example.livestreambackend.security.AccountUserDetailsService}).
 */
@ControllerAdvice
public class CurrentUserAdvice {

    @ModelAttribute("currentUserName")
    public String currentUserName(Authentication authentication) {
        if (authentication == null || authentication instanceof AnonymousAuthenticationToken) {
            return null;
        }
        if (authentication.getPrincipal() instanceof AccountUserDetails user
                && user.getDisplayName() != null && !user.getDisplayName().isBlank()) {
            return user.getDisplayName();
        }
        return authentication.getName();
    }
}
