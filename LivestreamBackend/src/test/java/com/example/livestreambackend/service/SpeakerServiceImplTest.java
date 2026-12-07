package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.AdminSpeakerRow;
import com.example.livestreambackend.dto.SpeakerForm;
import com.example.livestreambackend.dto.SpeakerOption;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.exception.SpeakerAlreadyExistsException;
import com.example.livestreambackend.model.Event;
import com.example.livestreambackend.model.Speaker;
import com.example.livestreambackend.model.Video;
import com.example.livestreambackend.repository.SpeakerRepository;
import com.example.livestreambackend.repository.VideoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class SpeakerServiceImplTest {

    private SpeakerRepository speakerRepository;
    private VideoRepository videoRepository;
    private SpeakerService speakerService;

    @BeforeEach
    void setUp() {
        speakerRepository = mock(SpeakerRepository.class);
        videoRepository = mock(VideoRepository.class);
        speakerService = new SpeakerServiceImpl(speakerRepository, videoRepository);
        when(speakerRepository.saveAndFlush(any(Speaker.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private static SpeakerForm form(String name) {
        SpeakerForm form = new SpeakerForm();
        form.setName(name);
        form.setBirthDate(LocalDate.of(2005, 6, 15));
        form.setTitle("  Klimaforsker ");
        form.setOrganization(" ");
        form.setBio("");
        form.setPhotoUrl(null);
        return form;
    }

    private static Speaker speaker(Long id, String name, LocalDate birthDate) {
        Speaker speaker = new Speaker(name, birthDate, "Klimaforsker", "KU", null, null);
        ReflectionTestUtils.setField(speaker, "id", id);
        return speaker;
    }

    // --- Create ---

    @Test
    void createSpeaker_savesTrimmedValues_andBlankFieldsAsNull() {
        Speaker anna = speakerService.createSpeaker(form("  Anna Holm  "));

        assertThat(anna.getName()).isEqualTo("Anna Holm");
        assertThat(anna.getBirthDate()).isEqualTo(LocalDate.of(2005, 6, 15));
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
    void findAllForAdmin_hasAgeAndVideoCount() {
        Speaker anna = speaker(1L, "Anna Holm", LocalDate.now().minusYears(21).minusDays(1));
        Speaker jonas = speaker(2L, "Jonas Berg", null);
        Event event = new Event("Folkemødet 2025", new BigDecimal("299.00"), "Allinge", 2025);
        Video video = new Video("Klimadebat", null, 45, new BigDecimal("49.00"), null, event, null);
        video.addSpeaker(anna);
        when(videoRepository.findAllBy()).thenReturn(List.of(video));
        when(speakerRepository.findAllByOrderByNameAsc()).thenReturn(List.of(anna, jonas));

        List<AdminSpeakerRow> rows = speakerService.findAllForAdmin();

        assertThat(rows).extracting(AdminSpeakerRow::getName).containsExactly("Anna Holm", "Jonas Berg");
        assertThat(rows.get(0).getAge()).isEqualTo(21);
        assertThat(rows.get(0).getVideoCount()).isEqualTo(1);
        assertThat(rows.get(1).getAge()).isNull();
        assertThat(rows.get(1).getVideoCount()).isZero();
    }

    @Test
    void findAllOptions_labelIsNameAndAge() {
        when(speakerRepository.findAllByOrderByNameAsc()).thenReturn(List.of(
                speaker(1L, "Anna Holm", LocalDate.now().minusYears(21).minusDays(1)),
                speaker(2L, "Jonas Berg", null)));

        assertThat(speakerService.findAllOptions()).extracting(SpeakerOption::getLabel)
                .containsExactly("Anna Holm, 21", "Jonas Berg");
    }

    // --- Edit ---

    @Test
    void getEditForm_isFilledWithTheCurrentValues() {
        when(speakerRepository.findById(1L)).thenReturn(Optional.of(speaker(1L, "Anna Holm", LocalDate.of(2005, 6, 15))));

        SpeakerForm form = speakerService.getEditForm(1L);

        assertThat(form.getName()).isEqualTo("Anna Holm");
        assertThat(form.getBirthDate()).isEqualTo(LocalDate.of(2005, 6, 15));
        assertThat(form.getOrganization()).isEqualTo("KU");
    }

    @Test
    void updateSpeaker_changesTheProfile() {
        Speaker anna = speaker(1L, "Anna Holm", LocalDate.of(2005, 6, 15));
        when(speakerRepository.findById(1L)).thenReturn(Optional.of(anna));

        SpeakerForm form = form(" Anna Holm Jensen ");
        form.setBirthDate(LocalDate.of(2004, 1, 1));
        speakerService.updateSpeaker(1L, form);

        assertThat(anna.getName()).isEqualTo("Anna Holm Jensen");
        assertThat(anna.getBirthDate()).isEqualTo(LocalDate.of(2004, 1, 1));
        assertThat(anna.getOrganization()).isNull();
    }

    @Test
    void updateSpeaker_toAnotherSpeakersName_isRejected_andNothingChanges() {
        Speaker anna = speaker(1L, "Anna Holm", LocalDate.of(2005, 6, 15));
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
}
