package com.example.livestreambackend.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.Collection;

/**
 * The logged-in user as Spring Security sees it, plus the account's name.
 * <p>
 * The username is still the e-mail (used everywhere as {@code Principal.getName()}).
 * The name is only kept so the header can greet the user by name
 * without looking the account up in the database on every page.
 */
public class AccountUserDetails extends User {

    private final String displayName;

    public AccountUserDetails(String email, String passwordHash,
                              Collection<? extends GrantedAuthority> authorities, String displayName) {
        super(email, passwordHash, authorities);
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
