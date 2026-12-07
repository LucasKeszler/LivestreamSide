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
 * <p>
 * The account is only "enabled" when the e-mail is verified. Spring Security refuses to log in a disabled
 * account (DisabledException), so nobody can use an e-mail they do not have access to.
 */
public class AccountUserDetails extends User {

    private final String displayName;

    public AccountUserDetails(String email, String passwordHash, boolean emailVerified,
                              Collection<? extends GrantedAuthority> authorities, String displayName) {
        // enabled = e-mail verified; the account is never expired or locked
        super(email, passwordHash, emailVerified, true, true, true, authorities);
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
