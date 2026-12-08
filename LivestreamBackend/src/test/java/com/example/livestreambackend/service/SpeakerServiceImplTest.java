package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.AdminSpeakerRow;
import com.example.livestreambackend.dto.SpeakerForm;
import com.example.livestreambackend.dto.SpeakerOption;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.exception.SpeakerAlreadyExistsException;
import com.example.livestreambackend.exception.SpeakerEmailInUseException;
import com.example.livestreambackend.model.Account;
import com.example.livestreambackend.model.Role;
import com.example.livestreambackend.model.Event;
import com.example.livestreambackend.model.Speaker;
import com.example.livestreambackend.model.Video;
import com.example.livestreambackend.repository.AccountRepository;
import com.example.livestreambackend.repository.SpeakerRepository;
import com.example.livestreambackend.repository.VideoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class SpeakerServiceImplTest {

    private SpeakerRepository speakerRepository;
    private VideoRepository videoRepository;
    private AccountRepository accountRepository;
    private SpeakerAccountService speakerAccountService;
    private SpeakerService speakerService;

    @BeforeEach
    void setUp() {
        speakerRepository = mock(SpeakerRepository.class);
        videoRepository = mock(VideoRepository.class);
        accountRepository = mock(AccountRepository.class);
        speakerAccountService = mock(SpeakerAccountService.class);
        speakerService = new SpeakerServiceImpl(speakerRepository, videoRepository, accountRepository, speakerAccountService);
        when(speakerRepository.saveAndFlush(any(Speaker.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private static SpeakerForm form(String name) {
        SpeakerForm form = new SpeakerForm();
        form.setName(name);
        form.setTitle("  Klimaforsker ");
        form.setOrganization(" ");
        form.setBio("");
        form.setPhotoUrl(null);
        return form;
    }

    private static Speaker speaker(Long id, String name) {
        Speaker speaker = new Speaker(name, "Klimaforsker", "KU", null, null);
        ReflectionTestUtils.setField(speaker, "id", id);
        return speaker;
    }

    // --- Create ---

    @Test
    void createSpeaker_savesTrimmedValues_andBlankFieldsAsNull() {
        Speaker anna = speakerService.createSpeaker(form("  Anna Holm  "));

        assertThat(anna.getName()).isEqualTo("Anna Holm");
        assertThat(anna.getTitle()).isEqualTo("Klimaforsker");
        assertThat(anna.getOrganization()).isNull();
        assertThat(anna.getBio()).isNull();
        verify(speakerRepository).saveAndFlush(anna);
    }

    @Test
    void createSpeaker_nameAlreadyUsed_throws_andSavesNothing() {
        when(speakerRepository.existsByNameIgnoreCase("Anna Holm")).thenReturn(true);

        assertThatThrownBy(() -> speakerService.createSpeaker(form("Anna Holm")))
                .isInstanceOf(SpeakerAlreadyExistsException.class);
        verify(speakerRepository, never()).saveAndFlush(any());
    }

    @Test
    void createSpeaker_translatesUniqueConstraintViolation() {
        when(speakerRepository.saveAndFlush(any(Speaker.class))).thenThrow(new DataIntegrityViolationException("dup"));

        assertThatThrownBy(() -> speakerService.createSpeaker(form("Anna Holm")))
                .isInstanceOf(SpeakerAlreadyExistsException.class);
    }

    // --- Lists ---

    @Test
    void findAllForAdmin_hasVideoCount() {
        Speaker anna = speaker(1L, "Anna Holm");
        Speaker jonas = speaker(2L, "Jonas Berg");
        Event event = new Event("Folkemødet 2025", new BigDecimal("299.00"), "Allinge", 2025);
        Video video = new Video("Klimadebat", null, 45, new BigDecimal("49.00"), null, event, null);
        video.addSpeaker(anna);
        when(videoRepository.findAllBy()).thenReturn(List.of(video));
        when(speakerRepository.findAllByOrderByNameAsc()).thenReturn(List.of(anna, jonas));

        List<AdminSpeakerRow> rows = speakerService.findAllForAdmin();

        assertThat(rows).extracting(AdminSpeakerRow::getName).containsExactly("Anna Holm", "Jonas Berg");
        assertThat(rows.get(0).getVideoCount()).isEqualTo(1);
        assertThat(rows.get(1).getVideoCount()).isZero();
    }

    @Test
    void findAllOptions_labelIsOnlyTheName() {
        when(speakerRepository.findAllByOrderByNameAsc()).thenReturn(List.of(
                speaker(1L, "Anna Holm"),
                speaker(2L, "Jonas Berg")));

        assertThat(speakerService.findAllOptions()).extracting(SpeakerOption::getLabel)
                .containsExactly("Anna Holm", "Jonas Berg");
    }

    // --- Edit ---

    @Test
    void getEditForm_isFilledWithTheCurrentValues() {
        when(speakerRepository.findById(1L)).thenReturn(Optional.of(speaker(1L, "Anna Holm")));

        SpeakerForm form = speakerService.getEditForm(1L);

        assertThat(form.getName()).isEqualTo("Anna Holm");
        assertThat(form.getOrganization()).isEqualTo("KU");
    }

    @Test
    void updateSpeaker_changesTheProfile() {
        Speaker anna = speaker(1L, "Anna Holm");
        when(speakerRepository.findById(1L)).thenReturn(Optional.of(anna));

        SpeakerForm form = form(" Anna Holm Jensen ");
        speakerService.updateSpeaker(1L, form);

        assertThat(anna.getName()).isEqualTo("Anna Holm Jensen");
        assertThat(anna.getOrganization()).isNull();
    }

    @Test
    void updateSpeaker_toAnotherSpeakersName_isRejected_andNothingChanges() {
        Speaker anna = speaker(1L, "Anna Holm");
        when(speakerRepository.findById(1L)).thenReturn(Optional.of(anna));
        when(speakerRepository.existsByNameIgnoreCaseAndIdNot("Jonas Berg", 1L)).thenReturn(true);

        assertThatThrownBy(() -> speakerService.updateSpeaker(1L, form("Jonas Berg")))
                .isInstanceOf(SpeakerAlreadyExistsException.class);
        assertThat(anna.getName()).isEqualTo("Anna Holm");
    }

    @Test
    void unknownSpeaker_throwsNotFound() {
        when(speakerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> speakerService.getEditForm(99L)).isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> speakerService.updateSpeaker(99L, form("X"))).isInstanceOf(NotFoundException.class);
    }

    // --- Speaker e-mail (user story B) ---

    @Test
    void createSpeaker_withEmail_normalisesIt_andLinksAnExistingAccount() {
        SpeakerForm form = form("Anna Holm");
        form.setEmail("  Anna@Example.COM ");

        Speaker anna = speakerService.createSpeaker(form);

        assertThat(anna.getEmail()).isEqualTo("anna@example.com");
        verify(speakerAccountService).linkIfAccountExists(anna);
    }

    @Test
    void createSpeaker_emailUsedByAnotherSpeaker_isRejected() {
        SpeakerForm form = form("Anna Holm");
        form.setEmail("jonas@example.com");
        when(speakerRepository.existsByEmail("jonas@example.com")).thenReturn(true);

        assertThatThrownBy(() -> speakerService.createSpeaker(form))
                .isInstanceOf(SpeakerEmailInUseException.class);
        verify(speakerRepository, never()).saveAndFlush(any());
    }

    @Test
    void updateSpeaker_emailUsedByAnotherSpeaker_isRejected_andNothingChanges() {
        Speaker anna = speaker(1L, "Anna Holm");
        when(speakerRepository.findById(1L)).thenReturn(Optional.of(anna));
        when(speakerRepository.existsByEmailAndIdNot("jonas@example.com", 1L)).thenReturn(true);
        SpeakerForm form = form("Anna Holm");
        form.setEmail("jonas@example.com");

        assertThatThrownBy(() -> speakerService.updateSpeaker(1L, form))
                .isInstanceOf(SpeakerEmailInUseException.class);
        assertThat(anna.getEmail()).isNull();
        verifyNoInteractions(speakerAccountService);
    }

    @Test
    void getLinkedAccountEmail_isTheLinkedAccount_orNull() {
        Speaker anna = speaker(1L, "Anna Holm");
        when(speakerRepository.findById(1L)).thenReturn(Optional.of(anna));
        when(accountRepository.findBySpeaker(anna)).thenReturn(Optional.empty());
        assertThat(speakerService.getLinkedAccountEmail(1L)).isNull();

        Account account = new Account("anna@example.com", "Anna", "hash", Role.USER);
        when(accountRepository.findBySpeaker(anna)).thenReturn(Optional.of(account));
        assertThat(speakerService.getLinkedAccountEmail(1L)).isEqualTo("anna@example.com");
    }
}
