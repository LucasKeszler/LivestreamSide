package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.ClaimState;
import com.example.livestreambackend.dto.MyTalks;
import com.example.livestreambackend.exception.SpeakerClaimException;
import com.example.livestreambackend.mail.EmailSender;
import com.example.livestreambackend.model.*;
import com.example.livestreambackend.repository.AccountRepository;
import com.example.livestreambackend.repository.SpeakerClaimRepository;
import com.example.livestreambackend.repository.SpeakerRepository;
import com.example.livestreambackend.repository.VideoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for the link between accounts and speaker profiles (user stories B and C).
 */
class SpeakerAccountServiceImplTest {

    private static final String EMAIL = "per@example.com";
    private static final LocalDateTime VERIFIED = LocalDateTime.of(2026, 12, 1, 9, 0);

    private AccountRepository accountRepository;
    private SpeakerRepository speakerRepository;
    private SpeakerClaimRepository claimRepository;
    private VideoRepository videoRepository;
    private EmailSender emailSender;
    private NotificationService notificationService;
    private SpeakerAccountService service;

    private Account account;
    private Speaker speaker;

    @BeforeEach
    void setUp() {
        accountRepository = mock(AccountRepository.class);
        speakerRepository = mock(SpeakerRepository.class);
        claimRepository = mock(SpeakerClaimRepository.class);
        videoRepository = mock(VideoRepository.class);
        emailSender = mock(EmailSender.class);
        notificationService = mock(NotificationService.class);
        service = new SpeakerAccountServiceImpl(accountRepository, speakerRepository, claimRepository,
                videoRepository, emailSender, notificationService);

        account = new Account(EMAIL, "Per", "hash", Role.USER);
        ReflectionTestUtils.setField(account, "id", 5L);
        speaker = new Speaker("Per Olsen", "Fisker", null, null);
        ReflectionTestUtils.setField(speaker, "id", 1L);

        when(accountRepository.findByEmail(EMAIL)).thenReturn(Optional.of(account));
        when(accountRepository.findWithSpeakerByEmail(EMAIL)).thenReturn(Optional.of(account));
        when(accountRepository.findBySpeaker(any())).thenReturn(Optional.empty());
        when(speakerRepository.findById(1L)).thenReturn(Optional.of(speaker));
    }

    private Account otherAccount() {
        Account other = new Account("anden@example.com", "Anden", "hash", Role.USER);
        ReflectionTestUtils.setField(other, "id", 9L);
        return other;
    }

    // ---------- Automatic link ----------

    @Test
    void linkIfEmailMatches_linksAVerifiedAccount_toTheProfileWithTheSameEmail() {
        account.markEmailVerified(VERIFIED);
        when(speakerRepository.findByEmail(EMAIL)).thenReturn(Optional.of(speaker));

        service.linkIfEmailMatches(account);

        assertThat(account.getSpeaker()).isSameAs(speaker);
        verify(notificationService).notify(eq(account), eq("Din konto er koblet til din talerprofil"),
                contains("Per Olsen"), eq("/my-talks"));
    }

    @Test
    void linkIfEmailMatches_doesNothing_forUnverifiedAccount() {
        when(speakerRepository.findByEmail(EMAIL)).thenReturn(Optional.of(speaker));

        service.linkIfEmailMatches(account);

        assertThat(account.isSpeaker()).isFalse();
        verifyNoInteractions(notificationService);
    }

    @Test
    void linkIfEmailMatches_doesNothing_whenTheProfileBelongsToAnotherAccount() {
        account.markEmailVerified(VERIFIED);
        when(speakerRepository.findByEmail(EMAIL)).thenReturn(Optional.of(speaker));
        when(accountRepository.findBySpeaker(speaker)).thenReturn(Optional.of(otherAccount()));

        service.linkIfEmailMatches(account);

        assertThat(account.isSpeaker()).isFalse();
    }

    @Test
    void linkIfEmailMatches_neverLinksAnAdmin() {
        Account admin = new Account("admin@example.com", "Admin", "hash", Role.ADMIN);
        admin.markEmailVerified(VERIFIED);
        when(speakerRepository.findByEmail("admin@example.com")).thenReturn(Optional.of(speaker));

        service.linkIfEmailMatches(admin);

        assertThat(admin.isSpeaker()).isFalse();
    }

    @Test
    void linkIfAccountExists_linksTheVerifiedAccount_whenTheAdminAddsTheEmail() {
        account.markEmailVerified(VERIFIED);
        speaker.changeEmail(EMAIL);

        service.linkIfAccountExists(speaker);

        assertThat(account.getSpeaker()).isSameAs(speaker);
    }

    @Test
    void linkIfAccountExists_doesNothing_withoutEmail() {
        service.linkIfAccountExists(speaker);

        verify(accountRepository, never()).findByEmail(any());
    }

    // ---------- Mine foredrag ----------

    @Test
    void getMyTalks_notLinked_saysWhetherTheEmailIsVerified() {
        MyTalks talks = service.getMyTalks(EMAIL);

        assertThat(talks.isLinked()).isFalse();
        assertThat(talks.isEmailVerified()).isFalse();
        verifyNoInteractions(videoRepository);
    }

    @Test
    void getMyTalks_listsTheSpeakersVideos_newestFirst_comingSoonLast() {
        account.markEmailVerified(VERIFIED);
        account.linkToSpeaker(speaker);
        Event event = new Event("Folkemødet 2025", new BigDecimal("299.00"), "Allinge", 2025);
        Video old = video(1L, "Gammel", event, LocalDateTime.of(2024, 6, 1, 10, 0));
        Video soon = video(2L, "Kommer snart", event, null);
        Video newest = video(3L, "Nyeste", event, LocalDateTime.of(2025, 6, 1, 10, 0));
        when(videoRepository.findDistinctBySpeakersIdAndHiddenFalse(1L)).thenReturn(List.of(old, soon, newest));

        MyTalks talks = service.getMyTalks(EMAIL);

        assertThat(talks.isLinked()).isTrue();
        assertThat(talks.getSpeakerName()).isEqualTo("Per Olsen");
        assertThat(talks.getVideos()).extracting("title").containsExactly("Nyeste", "Gammel", "Kommer snart");
    }

    private Video video(Long id, String title, Event event, LocalDateTime publishedAt) {
        Video video = new Video(title, "", 30, new BigDecimal("49.00"), null, event, publishedAt == null ? null : "ref-" + id);
        ReflectionTestUtils.setField(video, "id", id);
        ReflectionTestUtils.setField(video, "publishedAt", publishedAt);
        video.addSpeaker(speaker);
        return video;
    }

    // ---------- Claim state ----------

    @Test
    void claimState_guest_onFreeProfile_mustLogIn() {
        assertThat(service.getClaimState(null, 1L)).isEqualTo(ClaimState.LOGIN_REQUIRED);
    }

    @Test
    void claimState_guest_onLinkedProfile_seesNothing() {
        when(accountRepository.findBySpeaker(speaker)).thenReturn(Optional.of(otherAccount()));

        assertThat(service.getClaimState(null, 1L)).isEqualTo(ClaimState.HIDDEN);
    }

    @Test
    void claimState_followsTheRules() {
        assertThat(service.getClaimState(EMAIL, 1L)).isEqualTo(ClaimState.VERIFY_EMAIL);

        account.markEmailVerified(VERIFIED);
        assertThat(service.getClaimState(EMAIL, 1L)).isEqualTo(ClaimState.CAN_CLAIM);

        when(claimRepository.existsByAccountAndSpeakerAndStatus(account, speaker, SpeakerClaimStatus.PENDING))
                .thenReturn(true);
        assertThat(service.getClaimState(EMAIL, 1L)).isEqualTo(ClaimState.PENDING);
    }

    @Test
    void claimState_ownProfile() {
        account.markEmailVerified(VERIFIED);
        account.linkToSpeaker(speaker);
        when(accountRepository.findBySpeaker(speaker)).thenReturn(Optional.of(account));

        assertThat(service.getClaimState(EMAIL, 1L)).isEqualTo(ClaimState.OWN_PROFILE);
    }

    @Test
    void claimState_accountLinkedToAnotherProfile_cannotClaimMore() {
        account.markEmailVerified(VERIFIED);
        account.linkToSpeaker(new Speaker("Anden Taler"));

        assertThat(service.getClaimState(EMAIL, 1L)).isEqualTo(ClaimState.ALREADY_SPEAKER);
    }

    // ---------- Request, approve, reject ----------

    @Test
    void requestClaim_savesAPendingRequest() {
        account.markEmailVerified(VERIFIED);

        service.requestClaim(EMAIL, 1L, "  Jeg holdt fiskeridebatten  ");

        ArgumentCaptor<SpeakerClaim> saved = ArgumentCaptor.forClass(SpeakerClaim.class);
        verify(claimRepository).save(saved.capture());
        assertThat(saved.getValue().isPending()).isTrue();
        assertThat(saved.getValue().getMessage()).isEqualTo("Jeg holdt fiskeridebatten");
        assertThat(saved.getValue().getSpeaker()).isSameAs(speaker);
    }

    @Test
    void requestClaim_isRefused_whenNotAllowed() {
        // Not verified
        assertThatThrownBy(() -> service.requestClaim(EMAIL, 1L, null))
                .isInstanceOf(SpeakerClaimException.class)
                .hasMessageContaining("Bekræft din e-mail");

        // Already sent
        account.markEmailVerified(VERIFIED);
        when(claimRepository.existsByAccountAndSpeakerAndStatus(account, speaker, SpeakerClaimStatus.PENDING))
                .thenReturn(true);
        assertThatThrownBy(() -> service.requestClaim(EMAIL, 1L, null))
                .isInstanceOf(SpeakerClaimException.class)
                .hasMessageContaining("allerede sendt");

        verify(claimRepository, never()).save(any());
    }

    private SpeakerClaim pendingClaim() {
        SpeakerClaim claim = new SpeakerClaim(account, speaker, null, VERIFIED);
        when(claimRepository.findWithAccountAndSpeakerById(3L)).thenReturn(Optional.of(claim));
        return claim;
    }

    @Test
    void approveClaim_linksTheAccount_givesTheProfileTheEmail_andSendsAMail() {
        account.markEmailVerified(VERIFIED);
        SpeakerClaim claim = pendingClaim();

        service.approveClaim(3L);

        assertThat(claim.getStatus()).isEqualTo(SpeakerClaimStatus.APPROVED);
        assertThat(account.getSpeaker()).isSameAs(speaker);
        assertThat(speaker.getEmail()).isEqualTo(EMAIL);
        verify(emailSender).send(eq(EMAIL), eq("Din talerprofil er godkendt"), contains("Mine foredrag"));
        verify(notificationService).notify(eq(account), eq("Din talerprofil er godkendt"), contains("Per Olsen"),
                eq("/my-talks"));
    }

    @Test
    void approveClaim_keepsTheSpeakersExistingEmail() {
        account.markEmailVerified(VERIFIED);
        speaker.changeEmail("per.olsen@firma.dk");
        pendingClaim();

        service.approveClaim(3L);

        assertThat(speaker.getEmail()).isEqualTo("per.olsen@firma.dk");
    }

    @Test
    void approveClaim_isRefused_whenTheProfileIsAlreadyLinked() {
        account.markEmailVerified(VERIFIED);
        SpeakerClaim claim = pendingClaim();
        when(accountRepository.findBySpeaker(speaker)).thenReturn(Optional.of(otherAccount()));

        assertThatThrownBy(() -> service.approveClaim(3L)).isInstanceOf(SpeakerClaimException.class);
        assertThat(claim.isPending()).isTrue();
        assertThat(account.isSpeaker()).isFalse();
        verifyNoInteractions(emailSender, notificationService);
    }

    @Test
    void rejectClaim_rejects_andSendsAMail_withoutLinking() {
        SpeakerClaim claim = pendingClaim();

        service.rejectClaim(3L);

        assertThat(claim.getStatus()).isEqualTo(SpeakerClaimStatus.REJECTED);
        assertThat(account.isSpeaker()).isFalse();
        verify(emailSender).send(eq(EMAIL), eq("Din anmodning om en talerprofil"), anyString());
        verify(notificationService).notify(eq(account), eq("Din anmodning om en talerprofil er afvist"),
                contains("Per Olsen"), eq("/speakers/1"));
    }

    @Test
    void unlinkSpeaker_removesTheLink() {
        account.markEmailVerified(VERIFIED);
        account.linkToSpeaker(speaker);
        when(accountRepository.findBySpeaker(speaker)).thenReturn(Optional.of(account));

        service.unlinkSpeaker(1L);

        assertThat(account.isSpeaker()).isFalse();
    }
}
