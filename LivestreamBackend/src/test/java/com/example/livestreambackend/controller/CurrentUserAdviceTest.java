package com.example.livestreambackend.controller;

import com.example.livestreambackend.security.AccountUserDetails;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.User;

import static org.assertj.core.api.Assertions.assertThat;

class CurrentUserAdviceTest {

    private final CurrentUserAdvice advice = new CurrentUserAdvice();

    @Test
    void loggedInAccount_showsTheName() {
        var user = new AccountUserDetails("kunde@example.com", "hash", true, AuthorityUtils.createAuthorityList("ROLE_USER"), "Test Kunde");
        var auth = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());

        assertThat(advice.currentUserName(auth)).isEqualTo("Test Kunde");
    }

    @Test
    void blankName_fallsBackToTheEmail() {
        var user = new AccountUserDetails("kunde@example.com", "hash", true, AuthorityUtils.createAuthorityList("ROLE_USER"), " ");
        var auth = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());

        assertThat(advice.currentUserName(auth)).isEqualTo("kunde@example.com");
    }

    @Test
    void otherKindOfUser_fallsBackToTheEmail() {
        var user = User.withUsername("kunde@example.com").password("x").roles("USER").build();
        var auth = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());

        assertThat(advice.currentUserName(auth)).isEqualTo("kunde@example.com");
    }

    @Test
    void guest_hasNoName() {
        var guest = new AnonymousAuthenticationToken("key", "anonymousUser", AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS"));

        assertThat(advice.currentUserName(guest)).isNull();
        assertThat(advice.currentUserName(null)).isNull();
    }
}
