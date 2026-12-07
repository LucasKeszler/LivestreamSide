package com.example.livestreambackend.service;

import com.example.livestreambackend.exception.InvalidResetTokenException;
import com.example.livestreambackend.mail.EmailSender;
import com.example.livestreambackend.model.Account;
import com.example.livestreambackend.model.PasswordResetToken;
import com.example.livestreambackend.repository.AccountRepository;
import com.example.livestreambackend.repository.PasswordResetTokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;

@Service
public class PasswordResetServiceImpl implements PasswordResetService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final AccountRepository accountRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailSender emailSender;
    private final String baseUrl;
    private final Duration validity;
    private final Clock clock;

    @Autowired
    public PasswordResetServiceImpl(AccountRepository accountRepository,
                                    PasswordResetTokenRepository tokenRepository,
                                    PasswordEncoder passwordEncoder,
                                    EmailSender emailSender,
                                    @Value("${app.base-url:http://localhost:8080}") String baseUrl,
                                    @Value("${password-reset.validity-minutes:60}") long validityMinutes) {
        this(accountRepository, tokenRepository, passwordEncoder, emailSender, baseUrl,
                Duration.ofMinutes(validityMinutes), Clock.systemDefaultZone());
    }

    /**
     * For tests, so the time can be controlled.
     */
    PasswordResetServiceImpl(AccountRepository accountRepository,
                             PasswordResetTokenRepository tokenRepository,
                             PasswordEncoder passwordEncoder,
                             EmailSender emailSender,
                             String baseUrl,
                             Duration validity,
                             Clock clock) {
        this.accountRepository = accountRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailSender = emailSender;
        this.baseUrl = baseUrl;
        this.validity = validity;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void requestReset(String email) {
        Optional<Account> found = accountRepository.findByEmail(Account.normalizeEmail(email));
        if (found.isEmpty()) {
            return; // Same result for the caller as when the account exists
        }
        Account account = found.get();
        LocalDateTime now = LocalDateTime.now(clock);

        // Only the newest link works: older unused links are used up
        tokenRepository.findByAccountAndUsedAtIsNull(account).stream()
                .filter(old -> old.isUsable(now))
                .forEach(old -> old.markAsUsed(now));

        String token = newToken();
        tokenRepository.save(new PasswordResetToken(account, hash(token), now.plus(validity)));

        emailSender.send(account.getEmail(), "Nulstil din adgangskode", mailBody(account, token));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isTokenValid(String token) {
        return findUsable(token).isPresent();
    }

    @Override
    @Transactional
    public void resetPassword(String token, String newPassword) {
        PasswordResetToken resetToken = findUsable(token).orElseThrow(InvalidResetTokenException::new);
        resetToken.markAsUsed(LocalDateTime.now(clock));
        // Saved automatically at the end of the transaction (dirty checking)
        resetToken.getAccount().setPasswordHash(passwordEncoder.encode(newPassword));
    }

    private Optional<PasswordResetToken> findUsable(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        LocalDateTime now = LocalDateTime.now(clock);
        return tokenRepository.findByTokenHash(hash(token)).filter(t -> t.isUsable(now));
    }

    private String mailBody(Account account, String token) {
        return """
                Hej %s
                
                Vi har fået en anmodning om at nulstille adgangskoden til din konto.
                Klik på linket herunder for at vælge en ny adgangskode:
                
                %s/reset-password?token=%s
                
                Linket virker i %d minutter og kan kun bruges én gang.
                Har du ikke bedt om at nulstille din adgangskode, kan du bare se bort fra denne mail.
                """.formatted(account.getName(), baseUrl, token, validity.toMinutes());
    }

    /**
     * 32 random bytes, URL-safe, so the token can be put directly in the link.
     */
    private static String newToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    static String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }
}
