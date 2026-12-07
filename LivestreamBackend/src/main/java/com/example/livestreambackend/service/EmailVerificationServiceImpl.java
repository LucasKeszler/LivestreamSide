package com.example.livestreambackend.service;

import com.example.livestreambackend.mail.EmailSender;
import com.example.livestreambackend.model.Account;
import com.example.livestreambackend.model.EmailVerificationToken;
import com.example.livestreambackend.repository.AccountRepository;
import com.example.livestreambackend.repository.EmailVerificationTokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class EmailVerificationServiceImpl implements EmailVerificationService {

    private final AccountRepository accountRepository;
    private final EmailVerificationTokenRepository tokenRepository;
    private final SpeakerAccountService speakerAccountService;
    private final EmailSender emailSender;
    private final String baseUrl;
    private final Duration validity;
    private final Clock clock;

    @Autowired
    public EmailVerificationServiceImpl(AccountRepository accountRepository,
                                        EmailVerificationTokenRepository tokenRepository,
                                        SpeakerAccountService speakerAccountService,
                                        EmailSender emailSender,
                                        @Value("${app.base-url:http://localhost:8080}") String baseUrl,
                                        @Value("${email-verification.validity-hours:24}") long validityHours) {
        this(accountRepository, tokenRepository, speakerAccountService, emailSender, baseUrl,
                Duration.ofHours(validityHours), Clock.systemDefaultZone());
    }

    /**
     * For tests, so the time can be controlled.
     */
    EmailVerificationServiceImpl(AccountRepository accountRepository,
                                 EmailVerificationTokenRepository tokenRepository,
                                 SpeakerAccountService speakerAccountService,
                                 EmailSender emailSender,
                                 String baseUrl,
                                 Duration validity,
                                 Clock clock) {
        this.accountRepository = accountRepository;
        this.tokenRepository = tokenRepository;
        this.speakerAccountService = speakerAccountService;
        this.emailSender = emailSender;
        this.baseUrl = baseUrl;
        this.validity = validity;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void sendVerification(Account account) {
        if (account.isEmailVerified()) {
            return;
        }
        LocalDateTime now = LocalDateTime.now(clock);

        // Only the newest link works: older unused links are used up
        tokenRepository.findByAccountAndUsedAtIsNull(account).stream()
                .filter(old -> old.isUsable(now))
                .forEach(old -> old.markAsUsed(now));

        String token = OneTimeTokens.newToken();
        tokenRepository.save(new EmailVerificationToken(account, OneTimeTokens.hash(token), now.plus(validity)));

        emailSender.send(account.getEmail(), "Bekræft din e-mail", mailBody(account, token));
    }

    @Override
    @Transactional
    public void resendVerification(String email) {
        if (email == null || email.isBlank()) {
            return;
        }
        // Silent for unknown e-mails: the page must not reveal which e-mails have an account
        accountRepository.findByEmail(Account.normalizeEmail(email)).ifPresent(this::sendVerification);
    }

    @Override
    @Transactional
    public boolean verify(String token) {
        Optional<EmailVerificationToken> found = findUsable(token);
        if (found.isEmpty()) {
            return false;
        }
        LocalDateTime now = LocalDateTime.now(clock);
        EmailVerificationToken verificationToken = found.get();
        verificationToken.markAsUsed(now);

        // Saved automatically at the end of the transaction (dirty checking)
        Account account = verificationToken.getAccount();
        account.markEmailVerified(now);

        // A speaker whose e-mail the admin knows is linked right away ("Mine foredrag")
        speakerAccountService.linkIfEmailMatches(account);
        return true;
    }

    private Optional<EmailVerificationToken> findUsable(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        LocalDateTime now = LocalDateTime.now(clock);
        return tokenRepository.findByTokenHash(OneTimeTokens.hash(token)).filter(t -> t.isUsable(now));
    }

    private String mailBody(Account account, String token) {
        return """
                Hej %s

                Tak fordi du har oprettet en konto på DemokratipiloterneTV.
                Klik på linket herunder for at bekræfte, at e-mailen er din:

                %s/verify-email?token=%s

                Linket virker i %d timer og kan kun bruges én gang.
                Har du ikke oprettet en konto, kan du bare se bort fra denne mail.
                """.formatted(account.getName(), baseUrl, token, validity.toHours());
    }
}
