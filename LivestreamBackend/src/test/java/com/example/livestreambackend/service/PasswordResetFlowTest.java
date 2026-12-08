package com.example.livestreambackend.service;

import com.example.livestreambackend.mail.FakeEmailSender;
import com.example.livestreambackend.model.Account;
import com.example.livestreambackend.model.Role;
import com.example.livestreambackend.repository.AccountRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The whole flow on H2: request a link, read it in the test mailbox, set a new password.
 */
@SpringBootTest
class PasswordResetFlowTest {

    @Autowired
    private PasswordResetService passwordResetService;
    @Autowired
    private FakeEmailSender fakeEmailSender;
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void linkFromMailChangesThePasswordOnce() {
        String email = "reset-flow@example.com";
        accountRepository.save(new Account(email, "Mads", passwordEncoder.encode("gammelKode1"), Role.USER));

        passwordResetService.requestReset(email);

        String body = fakeEmailSender.findSentTo(email).getFirst().body();
        Matcher matcher = Pattern.compile("token=([A-Za-z0-9_-]+)").matcher(body);
        assertThat(matcher.find()).isTrue();
        String token = matcher.group(1);

        assertThat(passwordResetService.isTokenValid(token)).isTrue();
        passwordResetService.resetPassword(token, "nyKode1234");

        Account updated = accountRepository.findByEmail(email).orElseThrow();
        assertThat(passwordEncoder.matches("nyKode1234", updated.getPasswordHash())).isTrue();
        assertThat(passwordResetService.isTokenValid(token)).isFalse();
    }
}
