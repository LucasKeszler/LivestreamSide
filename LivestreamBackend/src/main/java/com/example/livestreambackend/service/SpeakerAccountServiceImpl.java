package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.AccountOverview;
import com.example.livestreambackend.dto.AdminClaimRow;
import com.example.livestreambackend.dto.CatalogVideo;
import com.example.livestreambackend.dto.ClaimState;
import com.example.livestreambackend.dto.MyTalks;
import com.example.livestreambackend.dto.SpeakerRef;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.exception.SpeakerClaimException;
import com.example.livestreambackend.mail.EmailSender;
import com.example.livestreambackend.model.Account;
import com.example.livestreambackend.model.Role;
import com.example.livestreambackend.model.Speaker;
import com.example.livestreambackend.model.SpeakerClaim;
import com.example.livestreambackend.model.SpeakerClaimStatus;
import com.example.livestreambackend.model.Video;
import com.example.livestreambackend.repository.AccountRepository;
import com.example.livestreambackend.repository.SpeakerClaimRepository;
import com.example.livestreambackend.repository.SpeakerRepository;
import com.example.livestreambackend.repository.VideoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class SpeakerAccountServiceImpl implements SpeakerAccountService {

    private final AccountRepository accountRepository;
    private final SpeakerRepository speakerRepository;
    private final SpeakerClaimRepository claimRepository;
    private final VideoRepository videoRepository;
    private final EmailSender emailSender;
    private final NotificationService notificationService;

    public SpeakerAccountServiceImpl(AccountRepository accountRepository,
                                     SpeakerRepository speakerRepository,
                                     SpeakerClaimRepository claimRepository,
                                     VideoRepository videoRepository,
                                     EmailSender emailSender,
                                     NotificationService notificationService) {
        this.accountRepository = accountRepository;
        this.speakerRepository = speakerRepository;
        this.claimRepository = claimRepository;
        this.videoRepository = videoRepository;
        this.emailSender = emailSender;
        this.notificationService = notificationService;
    }

    // ---------- Automatic link via the e-mail ----------

    @Override
    @Transactional
    public void linkIfEmailMatches(Account account) {
        if (!canBeLinked(account)) {
            return;
        }
        speakerRepository.findByEmail(account.getEmail())
                .filter(this::isFree)
                .ifPresent(speaker -> linkAutomatically(account, speaker));
    }

    @Override
    @Transactional
    public void linkIfAccountExists(Speaker speaker) {
        if (speaker.getEmail() == null || !isFree(speaker)) {
            return;
        }
        accountRepository.findByEmail(speaker.getEmail())
                .filter(this::canBeLinked)
                .ifPresent(account -> linkAutomatically(account, speaker));
    }

    /**
     * Links by the e-mail and tells the user under "Notifikationer".
     */
    private void linkAutomatically(Account account, Speaker speaker) {
        account.linkToSpeaker(speaker);
        notificationService.notify(account, "Din konto er koblet til din talerprofil",
                "Din konto er nu koblet til talerprofilen %s. Du kan se dine foredrag gratis under \"Mine foredrag\"."
                        .formatted(speaker.getName()),
                "/my-talks");
    }

    /**
     * Only a verified, not yet linked, non-admin account can become a speaker's account.
     */
    private boolean canBeLinked(Account account) {
        return account.isEmailVerified() && !account.isSpeaker() && account.getRole() != Role.ADMIN;
    }

    /**
     * True if no account is linked to the speaker profile yet.
     */
    private boolean isFree(Speaker speaker) {
        return accountRepository.findBySpeaker(speaker).isEmpty();
    }

    // ---------- Pages for the logged-in user ----------

    @Override
    @Transactional(readOnly = true)
    public MyTalks getMyTalks(String email) {
        Account account = findAccountWithSpeaker(email);
        Speaker speaker = account.getSpeaker();
        if (speaker == null) {
            return MyTalks.notLinked(account.isEmailVerified());
        }

        List<CatalogVideo> videos = videoRepository.findDistinctBySpeakersIdAndHiddenFalse(speaker.getId()).stream()
                // Newest upload first, like the front page; "coming soon" (no upload yet) last
                .sorted(Comparator.comparing(Video::getPublishedAt, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(video -> video.getTitle().toLowerCase(Locale.ROOT)))
                .map(this::toCatalogVideo)
                .toList();
        return MyTalks.of(speaker.getId(), speaker.getName(), speaker.getRoleText(), speaker.getPhotoUrl(), videos);
    }

    @Override
    @Transactional(readOnly = true)
    public AccountOverview getAccountOverview(String email) {
        Account account = findAccountWithSpeaker(email);
        Speaker speaker = account.getSpeaker();
        return new AccountOverview(account.getName(), account.getEmail(), account.isEmailVerified(),
                account.getRole() == Role.ADMIN,
                speaker == null ? null : speaker.getId(), speaker == null ? null : speaker.getName());
    }

    // ---------- "Gør krav på profilen" ----------

    @Override
    @Transactional(readOnly = true)
    public ClaimState getClaimState(String email, Long speakerId) {
        Speaker speaker = findSpeaker(speakerId);
        Optional<Account> owner = accountRepository.findBySpeaker(speaker);
        if (email == null) {
            return owner.isPresent() ? ClaimState.HIDDEN : ClaimState.LOGIN_REQUIRED;
        }

        Account account = findAccountWithSpeaker(email);
        if (owner.isPresent()) {
            return owner.get().getId().equals(account.getId()) ? ClaimState.OWN_PROFILE : ClaimState.HIDDEN;
        }
        if (account.getRole() == Role.ADMIN) {
            return ClaimState.HIDDEN;
        }
        if (account.isSpeaker()) {
            return ClaimState.ALREADY_SPEAKER;
        }
        if (!account.isEmailVerified()) {
            return ClaimState.VERIFY_EMAIL;
        }
        if (claimRepository.existsByAccountAndSpeakerAndStatus(account, speaker, SpeakerClaimStatus.PENDING)) {
            return ClaimState.PENDING;
        }
        return ClaimState.CAN_CLAIM;
    }

    @Override
    @Transactional
    public void requestClaim(String email, Long speakerId, String message) {
        // Same rules as on the page, checked again here, so the button cannot be skipped with a direct POST
        ClaimState state = getClaimState(email, speakerId);
        switch (state) {
            case CAN_CLAIM -> {
                Account account = findAccountWithSpeaker(email);
                Speaker speaker = findSpeaker(speakerId);
                claimRepository.save(new SpeakerClaim(account, speaker, blankToNull(message), LocalDateTime.now()));
            }
            case PENDING -> throw new SpeakerClaimException("Du har allerede sendt en anmodning om denne profil. Admin ser på den.");
            case VERIFY_EMAIL -> throw new SpeakerClaimException("Bekræft din e-mail først. Du kan få et nyt link under \"Min konto\".");
            case ALREADY_SPEAKER -> throw new SpeakerClaimException("Din konto er allerede koblet til en talerprofil.");
            case OWN_PROFILE -> throw new SpeakerClaimException("Profilen er allerede din.");
            default -> throw new SpeakerClaimException("Du kan ikke gøre krav på denne profil.");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminClaimRow> getPendingClaims() {
        return claimRepository.findByStatusOrderByCreatedAtAsc(SpeakerClaimStatus.PENDING).stream()
                .map(claim -> new AdminClaimRow(claim.getId(),
                        claim.getAccount().getName(), claim.getAccount().getEmail(),
                        claim.getSpeaker().getId(), claim.getSpeaker().getName(), claim.getSpeaker().getRoleText(),
                        claim.getMessage(), claim.getCreatedAt()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long countPendingClaims() {
        return claimRepository.countByStatus(SpeakerClaimStatus.PENDING);
    }

    @Override
    @Transactional
    public void approveClaim(Long claimId) {
        SpeakerClaim claim = findClaim(claimId);
        Account account = claim.getAccount();
        Speaker speaker = claim.getSpeaker();

        if (!isFree(speaker)) {
            throw new SpeakerClaimException("Profilen er allerede koblet til en anden konto. Afvis anmodningen.");
        }
        if (account.isSpeaker()) {
            throw new SpeakerClaimException("Kontoen er allerede koblet til en anden talerprofil. Afvis anmodningen.");
        }
        if (!account.isEmailVerified()) {
            throw new SpeakerClaimException("Kontoens e-mail er ikke bekræftet.");
        }

        claim.approve(LocalDateTime.now());
        account.linkToSpeaker(speaker);
        // Next time the speaker is linked automatically by the e-mail, and the admin can see it on the profile
        if (speaker.getEmail() == null && !speakerRepository.existsByEmail(account.getEmail())) {
            speaker.changeEmail(account.getEmail());
        }

        notificationService.notify(account, "Din talerprofil er godkendt",
                "Admin har godkendt, at du er %s. Du kan nu se dine foredrag under \"Mine foredrag\"."
                        .formatted(speaker.getName()),
                "/my-talks");
        emailSender.send(account.getEmail(), "Din talerprofil er godkendt", """
                Hej %s

                Admin har godkendt, at du er %s på DemokratipiloterneTV.
                Du kan nu se dine foredrag under "Mine foredrag" i profilmenuen øverst til højre.
                """.formatted(account.getName(), speaker.getName()));
    }

    @Override
    @Transactional
    public void rejectClaim(Long claimId) {
        SpeakerClaim claim = findClaim(claimId);
        claim.reject(LocalDateTime.now());

        Account account = claim.getAccount();
        notificationService.notify(account, "Din anmodning om en talerprofil er afvist",
                "Vi kunne desværre ikke bekræfte, at du er %s. Mener du, at det er en fejl, er du velkommen til at kontakte os."
                        .formatted(claim.getSpeaker().getName()),
                "/speakers/" + claim.getSpeaker().getId());
        emailSender.send(account.getEmail(), "Din anmodning om en talerprofil", """
                Hej %s

                Vi kunne desværre ikke bekræfte, at du er %s, så din anmodning er afvist.
                Mener du, at det er en fejl, er du velkommen til at kontakte os.
                """.formatted(account.getName(), claim.getSpeaker().getName()));
    }

    @Override
    @Transactional
    public void unlinkSpeaker(Long speakerId) {
        accountRepository.findBySpeaker(findSpeaker(speakerId)).ifPresent(Account::unlinkSpeaker);
    }

    // ---------- Helpers ----------

    private Account findAccountWithSpeaker(String email) {
        return accountRepository.findWithSpeakerByEmail(Account.normalizeEmail(email))
                .orElseThrow(() -> new NotFoundException("Kontoen findes ikke"));
    }

    private Speaker findSpeaker(Long speakerId) {
        return speakerRepository.findById(speakerId)
                .orElseThrow(() -> new NotFoundException("Taleren findes ikke"));
    }

    private SpeakerClaim findClaim(Long claimId) {
        return claimRepository.findWithAccountAndSpeakerById(claimId)
                .orElseThrow(() -> new NotFoundException("Anmodningen findes ikke"));
    }

    private CatalogVideo toCatalogVideo(Video video) {
        List<SpeakerRef> speakers = video.getSpeakers().stream()
                .sorted(Comparator.comparing(Speaker::getName))
                .map(speaker -> new SpeakerRef(speaker.getId(), speaker.getName()))
                .toList();
        return new CatalogVideo(video.getId(), video.getTitle(), video.getDescription(), speakers,
                video.getDurationMinutes(), video.getPrice(), video.getThumbnailUrl(), video.isAvailable(),
                video.getViewCount(), video.getPublishedAt());
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
