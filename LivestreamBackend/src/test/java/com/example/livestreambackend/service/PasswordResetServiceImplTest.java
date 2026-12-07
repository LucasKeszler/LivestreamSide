package com.example.livestreambackend.service;

import com.example.livestreambackend.exception.InvalidResetTokenException;
import com.example.livestreambackend.mail.EmailSender;
import com.example.livestreambackend.model.Account;
import com.example.livestreambackend.model.PasswordResetToken;
import com.example.livestreambackend.model.Role;
import com.example.livestreambackend.repository.AccountRepository;
import com.example.livestreambackend.repository.PasswordResetTokenRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.*;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for "Glemt adgangskode". Repositories, encoder and mail sender are mocks; the clock is fixed.
 */
class PasswordResetServiceImplTest {

    private static final String EMAIL = "mads@example.com";
    private static final Instant START = Instant.parse("2026-12-05T12:00:00Z");

    private AccountRepository accountRepository;
    private PasswordResetTokenRepository tokenRepository;
    private PasswordEncoder passwordEncoder;
    private EmailSender emailSender;
    private Account account;

    @BeforeEach
    void setUp() {
        accountRepository = mock(AccountRepository.class);
        tokenRepository = mock(PasswordResetTokenRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        emailSender = mock(EmailSender.class);
        account = new Account(EMAIL, "Mads", "old-hash", Role.USER);

        when(accountRepository.findByEmail(EMAIL)).thenReturn(Optional.of(account));
        when(tokenRepository.save(any(PasswordResetToken.class))).thenAnswer(inv -> inv.getArgument(0));
        when(passwordEncoder.encode(anyString())).thenAnswer(inv -> "encoded:" + inv.getArgument(0));
    }

    private PasswordResetService serviceAt(Instant time) {
        return new PasswordResetServiceImpl(accountRepository, tokenRepository, passwordEncoder, emailSender,
                "http://localhost:8080", Duration.ofMinutes(60), Clock.fixed(time, ZoneOffset.UTC));
    }

    /**
     * Requests a reset and returns the token from the link in the mail.
     */
    private String requestAndReadToken() {
        serviceAt(START).requestReset(" Mads@Example.com ");
        ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
        verify(emailSender).send(eq(EMAIL), anyString(), body.capture());
        Matcher matcher = Pattern.compile("reset-password\\?token=([A-Za-z0-9_-]+)").matcher(body.getValue());
        assertThat(matcher.find()).isTrue();
        return matcher.group(1);
    }

    /**
     * Makes the repository find the token that was saved in requestReset.
     */
    private PasswordResetToken savedToken(String rawToken) {
        ArgumentCaptor<PasswordResetToken> saved = ArgumentCaptor.forClass(PasswordResetToken.class);
        verify(tokenRepository).save(saved.capture());
        when(tokenRepository.findByTokenHash(PasswordResetServiceImpl.hash(rawToken)))
                .thenReturn(Optional.of(saved.getValue()));
        return saved.getValue();
    }

    @Test
    void requestReset_mailsALinkThatExpiresAfterTheFixedTime() {
        String token = requestAndReadToken();
        PasswordResetToken saved = savedToken(token);

        assertThat(saved.getExpiresAt()).isEqualTo(LocalDateTime.of(2026, 12, 5, 13, 0));
        assertThat(saved.getAccount()).isSameAs(account);
    }

    @Test
    void requestReset_storesOnlyAHashOfTheToken() {
        String token = requestAndReadToken();

        assertThat(PasswordResetServiceImpl.hash(token)).hasSize(64).isNotEqualTo(token);
    }

    @Test
    void requestReset_unknownEmail_sendsNothingAndGivesNoError() {
        when(accountRepository.findByEmail("ukendt@example.com")).thenReturn(Optional.empty());

        serviceAt(START).requestReset("ukendt@example.com");

        verifyNoInteractions(emailSender);
        verify(tokenRepository, never()).save(any());
    }

    @Test
    void requestReset_usesUpOlderLinks() {
        PasswordResetToken older = new PasswordResetToken(account, "older", LocalDateTime.of(2026, 12, 5, 12, 30));
        when(tokenRepository.findByAccountAndUsedAtIsNull(account)).thenReturn(List.of(older));

        serviceAt(START).requestReset(EMAIL);

        assertThat(older.isUsable(LocalDateTime.of(2026, 12, 5, 12, 0))).isFalse();
    }

    @Test
    void resetPassword_setsNewHashedPasswordAndUsesUpTheLink() {
        String token = requestAndReadToken();
        PasswordResetToken saved = savedToken(token);

        serviceAt(START.plusSeconds(600)).resetPassword(token, "nyKode123");

        assertThat(account.getPasswordHash()).isEqualTo("encoded:nyKode123");
        assertThat(saved.getUsedAt()).isNotNull();
    }

    @Test
    void resetPassword_sameLinkTwice_isRejected() {
        String token = requestAndReadToken();
        savedToken(token);
        PasswordResetService service = serviceAt(START.plusSeconds(600));
        service.resetPassword(token, "nyKode123");

        assertThatThrownBy(() -> service.resetPassword(token, "andenKode123"))
                .isInstanceOf(InvalidResetTokenException.class);
        assertThat(account.getPasswordHash()).isEqualTo("encoded:nyKode123");
    }

    @Test
    void resetPassword_expiredLink_isRejectedAndPasswordUnchanged() {
        String token = requestAndReadToken();
        savedToken(token);

        assertThatThrownBy(() -> serviceAt(START.plus(Duration.ofMinutes(61))).resetPassword(token, "nyKode123"))
                .isInstanceOf(InvalidResetTokenException.class);
        assertThat(account.getPasswordHash()).isEqualTo("old-hash");
    }

    @Test
    void isTokenValid_unknownOrEmptyToken_isFalse() {
        PasswordResetService service = serviceAt(START);

        assertThat(service.isTokenValid("findes-ikke")).isFalse();
        assertThat(service.isTokenValid(null)).isFalse();
        assertThat(service.isTokenValid("")).isFalse();
    }
}
