package com.example.livestreambackend.service;

import com.example.livestreambackend.mail.EmailSender;
import com.example.livestreambackend.model.Account;
import com.example.livestreambackend.model.EmailVerificationToken;
import com.example.livestreambackend.model.Role;
import com.example.livestreambackend.repository.AccountRepository;
import com.example.livestreambackend.repository.EmailVerificationTokenRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.*;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for "Bekræft din e-mail" (user story A). Repositories and mail sender are mocks; the clock is fixed.
 */
class EmailVerificationServiceImplTest {

    private static final String EMAIL = "per@example.com";
    private static final Instant START = Instant.parse("2026-12-07T12:00:00Z");

    private AccountRepository accountRepository;
    private EmailVerificationTokenRepository tokenRepository;
    private SpeakerAccountService speakerAccountService;
    private EmailSender emailSender;
    private Account account;

    @BeforeEach
    void setUp() {
        accountRepository = mock(AccountRepository.class);
        tokenRepository = mock(EmailVerificationTokenRepository.class);
        speakerAccountService = mock(SpeakerAccountService.class);
        emailSender = mock(EmailSender.class);
        account = new Account(EMAIL, "Per", "hash", Role.USER);

        when(accountRepository.findByEmail(EMAIL)).thenReturn(Optional.of(account));
        when(tokenRepository.save(any(EmailVerificationToken.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private EmailVerificationService serviceAt(Instant time) {
        return new EmailVerificationServiceImpl(accountRepository, tokenRepository, speakerAccountService, emailSender,
                "http://localhost:8080", Duration.ofHours(24), Clock.fixed(time, ZoneOffset.UTC));
    }

    /**
     * Sends the verification mail and returns the raw token from the link; the repository then finds the saved token.
     */
    private String sendAndReadToken() {
        serviceAt(START).sendVerification(account);

        ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
        verify(emailSender).send(eq(EMAIL), eq("Bekræft din e-mail"), body.capture());
        Matcher matcher = Pattern.compile("verify-email\\?token=([A-Za-z0-9_-]+)").matcher(body.getValue());
        assertThat(matcher.find()).isTrue();
        String token = matcher.group(1);

        ArgumentCaptor<EmailVerificationToken> saved = ArgumentCaptor.forClass(EmailVerificationToken.class);
        verify(tokenRepository).save(saved.capture());
        when(tokenRepository.findByTokenHash(OneTimeTokens.hash(token))).thenReturn(Optional.of(saved.getValue()));
        return token;
    }

    @Test
    void sendVerification_mailsALink_andStoresOnlyTheHash() {
        String token = sendAndReadToken();

        ArgumentCaptor<EmailVerificationToken> saved = ArgumentCaptor.forClass(EmailVerificationToken.class);
        verify(tokenRepository).save(saved.capture());
        assertThat(saved.getValue().getAccount()).isSameAs(account);
        assertThat(saved.getValue().getExpiresAt()).isEqualTo(LocalDateTime.of(2026, 12, 8, 12, 0));
        // The raw token is never stored
        assertThat(OneTimeTokens.hash(token)).isNotEqualTo(token);
    }

    @Test
    void verify_marksTheEmailVerified_andTriesToLinkTheSpeaker() {
        String token = sendAndReadToken();

        boolean result = serviceAt(START.plusSeconds(60)).verify(token);

        assertThat(result).isTrue();
        assertThat(account.isEmailVerified()).isTrue();
        verify(speakerAccountService).linkIfEmailMatches(account);
    }

    @Test
    void verify_linkCanOnlyBeUsedOnce() {
        String token = sendAndReadToken();
        serviceAt(START).verify(token);

        assertThat(serviceAt(START).verify(token)).isFalse();
    }

    @Test
    void verify_expiredLink_doesNothing() {
        String token = sendAndReadToken();

        boolean result = serviceAt(START.plus(Duration.ofHours(25))).verify(token);

        assertThat(result).isFalse();
        assertThat(account.isEmailVerified()).isFalse();
        verifyNoInteractions(speakerAccountService);
    }

    @Test
    void verify_unknownOrMissingToken_isFalse() {
        when(tokenRepository.findByTokenHash(anyString())).thenReturn(Optional.empty());

        assertThat(serviceAt(START).verify("ukendt")).isFalse();
        assertThat(serviceAt(START).verify(null)).isFalse();
        assertThat(serviceAt(START).verify(" ")).isFalse();
    }

    @Test
    void resend_usesUpTheOldLink() {
        EmailVerificationToken old = new EmailVerificationToken(account, "a".repeat(64),
                LocalDateTime.of(2026, 12, 8, 0, 0));
        when(tokenRepository.findByAccountAndUsedAtIsNull(account)).thenReturn(List.of(old));

        serviceAt(START).resendVerification(" Per@Example.com ");

        assertThat(old.isUsable(LocalDateTime.of(2026, 12, 7, 12, 0))).isFalse();
        verify(emailSender).send(eq(EMAIL), eq("Bekræft din e-mail"), anyString());
    }

    @Test
    void alreadyVerified_getsNoMail() {
        account.markEmailVerified(LocalDateTime.of(2026, 12, 1, 9, 0));

        serviceAt(START).sendVerification(account);

        verifyNoInteractions(emailSender);
        verify(tokenRepository, never()).save(any());
    }

    @Test
    void resend_unknownOrBlankEmail_doesNothing_andThrowsNothing() {
        when(accountRepository.findByEmail("ukendt@example.com")).thenReturn(Optional.empty());

        serviceAt(START).resendVerification("ukendt@example.com");
        serviceAt(START).resendVerification(" ");
        serviceAt(START).resendVerification(null);

        verifyNoInteractions(emailSender);
    }
}
