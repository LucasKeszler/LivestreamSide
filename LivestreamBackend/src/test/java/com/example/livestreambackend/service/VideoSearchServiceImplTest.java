package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.SpeakerListItem;
import com.example.livestreambackend.dto.SpeakerDirectory;
import com.example.livestreambackend.dto.SpeakerProfile;
import com.example.livestreambackend.dto.SpeakerSuggestion;
import com.example.livestreambackend.dto.SpeakerYear;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.dto.VideoSearchResult;
import com.example.livestreambackend.model.Account;
import com.example.livestreambackend.model.Event;
import com.example.livestreambackend.model.Role;
import com.example.livestreambackend.model.Speaker;
import com.example.livestreambackend.model.Video;
import com.example.livestreambackend.repository.AccountRepository;
import com.example.livestreambackend.repository.EventRepository;
import com.example.livestreambackend.repository.SpeakerRepository;
import com.example.livestreambackend.repository.VideoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class VideoSearchServiceImplTest {

    private VideoRepository videoRepository;
    private EventRepository eventRepository;
    private SpeakerRepository speakerRepository;
    private AccountRepository accountRepository;
    private VideoSearchService searchService;

    private Event event2025;
    private Event event2026;
    private Speaker mette;

    @BeforeEach
    void setUp() {
        videoRepository = mock(VideoRepository.class);
        eventRepository = mock(EventRepository.class);
        speakerRepository = mock(SpeakerRepository.class);
        accountRepository = mock(AccountRepository.class);
        searchService = new VideoSearchServiceImpl(videoRepository, eventRepository, speakerRepository, accountRepository);

        event2025 = new Event("Folkemødet 2025", new BigDecimal("249.00"), "Allinge", 2025);
        event2026 = new Event("Folkemødet 2026", new BigDecimal("299.00"), "Allinge", 2026);

        // Mette is the same speaker in two videos (the same object, like when loaded from the database)
        mette = new Speaker("Mette Hansen");
        Video klima = video("Klimadebat", event2026, "vid-1", mette);
        Video skole = video("Fremtidens skole", event2026, null, new Speaker("Lars Jensen"));
        Video sundhed = video("Sundhed for alle", event2025, "vid-3", mette, new Speaker("Ali Khan"));

        when(videoRepository.findAllByHiddenFalse()).thenReturn(List.of(klima, skole, sundhed));
    }

    private Video video(String title, Event event, String reference, Speaker... speakers) {
        Video video = new Video(title, "Beskrivelse", 45, new BigDecimal("49.00"), null, event, reference);
        for (Speaker speaker : speakers) {
            video.addSpeaker(speaker);
        }
        return video;
    }

    private List<String> titles(List<VideoSearchResult> results) {
        return results.stream().map(VideoSearchResult::getTitle).toList();
    }

    @Test
    void noFilters_returnsAllVideos_newestYearFirstThenByTitle() {
        List<VideoSearchResult> results = searchService.search(null, null);

        assertThat(titles(results)).containsExactly("Fremtidens skole", "Klimadebat", "Sundhed for alle");
    }

    @Test
    void searchesInTitle_ignoringCase() {
        assertThat(titles(searchService.search("KLIMA", null))).containsExactly("Klimadebat");
    }

    @Test
    void searchesInSpeakerName() {
        assertThat(titles(searchService.search("mette", null)))
                .containsExactly("Klimadebat", "Sundhed for alle");
    }

    @Test
    void filtersOnYear() {
        assertThat(titles(searchService.search(null, 2025))).containsExactly("Sundhed for alle");
    }

    @Test
    void combinesTextAndYear() {
        assertThat(titles(searchService.search("mette", 2026))).containsExactly("Klimadebat");
    }

    @Test
    void blankQueryMeansNoTextSearch() {
        assertThat(searchService.search("   ", null)).hasSize(3);
    }

    @Test
    void noMatch_returnsEmptyList() {
        assertThat(searchService.search("findes ikke", null)).isEmpty();
    }

    @Test
    void resultContainsYearEventSpeakersAndAvailability() {
        VideoSearchResult result = searchService.search("sundhed", null).getFirst();

        assertThat(result.getYear()).isEqualTo(2025);
        assertThat(result.getEventTitle()).isEqualTo("Folkemødet 2025");
        assertThat(result.getSpeakerNames()).containsExactly("Ali Khan", "Mette Hansen");
        assertThat(result.isAvailable()).isTrue();
        assertThat(result.getPrice()).isEqualByComparingTo("49.00");
    }

    @Test
    void getAvailableYears_returnsYearsNewestFirst() {
        when(eventRepository.findAllByOrderByYearDesc()).thenReturn(List.of(event2026, event2025));

        assertThat(searchService.getAvailableYears()).containsExactly(2026, 2025);
    }

    // --- Speakers in the search suggestions ---

    @Test
    void speakers_matchingName_withTheirNumberOfVideos() {
        List<SpeakerSuggestion> speakers = searchService.searchSpeakers("METTE");

        assertThat(speakers).hasSize(1);
        assertThat(speakers.getFirst().getName()).isEqualTo("Mette Hansen");
        assertThat(speakers.getFirst().getVideoCount()).isEqualTo(2);
        assertThat(speakers.getFirst().getPhotoUrl()).isNull(); // no picture: the page shows a default one
    }

    @Test
    void speakers_areSortedByName() {
        // "a" is in "Mette Hansen", "Lars Jensen" and "Ali Khan"
        assertThat(searchService.searchSpeakers("a")).extracting(SpeakerSuggestion::getName)
                .containsExactly("Ali Khan", "Lars Jensen", "Mette Hansen");
    }

    @Test
    void speakers_includeThePictureWhenTheSpeakerHasOne() {
        ReflectionTestUtils.setField(mette, "photoUrl", "https://cdn.example/mette.jpg");

        assertThat(searchService.searchSpeakers("mette").getFirst().getPhotoUrl())
                .isEqualTo("https://cdn.example/mette.jpg");
    }

    @Test
    void speakers_blankSearch_givesNoSpeakers() {
        assertThat(searchService.searchSpeakers("  ")).isEmpty();
        assertThat(searchService.searchSpeakers(null)).isEmpty();
    }

    @Test
    void speakers_atMostFive() {
        List<Video> videos = java.util.stream.IntStream.rangeClosed(1, 7)
                .mapToObj(i -> video("Debat " + i, event2026, "vid", new Speaker("Taler " + i)))
                .toList();
        when(videoRepository.findAllByHiddenFalse()).thenReturn(videos);

        assertThat(searchService.searchSpeakers("taler")).hasSize(VideoSearchService.MAX_SPEAKER_SUGGESTIONS);
    }

    // --- Speaker profile ---

    @Test
    void speakerProfile_groupsTheSpeakersVideosByYear_newestFirst() {
        ReflectionTestUtils.setField(mette, "id", 7L);
        when(speakerRepository.findById(7L)).thenReturn(java.util.Optional.of(mette));

        SpeakerProfile profile = searchService.getSpeakerProfile(7L);

        assertThat(profile.getName()).isEqualTo("Mette Hansen");
        assertThat(profile.getYears()).extracting(SpeakerYear::getYear).containsExactly(2026, 2025);
        assertThat(titles(profile.getYears().get(0).getVideos())).containsExactly("Klimadebat");
        assertThat(titles(profile.getYears().get(1).getVideos())).containsExactly("Sundhed for alle");
        assertThat(profile.getVideoCount()).isEqualTo(2);
        assertThat(profile.getFirstYear()).isEqualTo(2025);
        assertThat(profile.getLatestYear()).isEqualTo(2026);
    }

    @Test
    void speakerProfile_showsTitleAndOrganisation_withoutExtraCommas() {
        Speaker anna = new Speaker("Anna Holm", "Klimaforsker", null, "Forsker i klimaøkonomi.", null);
        ReflectionTestUtils.setField(anna, "id", 8L);
        when(speakerRepository.findById(8L)).thenReturn(java.util.Optional.of(anna));

        SpeakerProfile profile = searchService.getSpeakerProfile(8L);

        assertThat(profile.getRole()).isEqualTo("Klimaforsker");
        assertThat(profile.getName()).isEqualTo("Anna Holm");
        assertThat(profile.getBio()).isEqualTo("Forsker i klimaøkonomi.");
        // Not in any visible video yet: the profile is still shown, just without videos
        assertThat(profile.getYears()).isEmpty();
        assertThat(profile.getFirstYear()).isNull();
    }

    @Test
    void speakerProfile_unknownSpeaker_throwsNotFound() {
        when(speakerRepository.findById(99L)).thenReturn(java.util.Optional.empty());

        org.assertj.core.api.Assertions.assertThatThrownBy(() -> searchService.getSpeakerProfile(99L))
                .isInstanceOf(NotFoundException.class);
    }

    // --- All speakers ("Talere" page) ---

    @Test
    void speakerDirectory_all_inDanishOrder_withVideoCounts_andAvailableLetters() {
        Speaker ojvind = new Speaker("Øjvind Lund");
        Speaker anna = new Speaker("anna Holm");
        when(videoRepository.findAllByHiddenFalse()).thenReturn(List.of(
                video("Klimadebat", event2026, "vid-1", mette, ojvind),
                video("Sundhed for alle", event2025, "vid-3", mette, new Speaker("Ali Khan"), anna)));

        SpeakerDirectory directory = searchService.getSpeakerDirectory(null);

        assertThat(directory.isAll()).isTrue();
        // Æ, Ø and Å come after Z in Danish
        assertThat(directory.getSpeakers()).extracting(SpeakerListItem::getName)
                .containsExactly("Ali Khan", "anna Holm", "Mette Hansen", "Øjvind Lund");
        // Mette is in both videos (the same speaker), so she is listed once with 2 videos
        assertThat(directory.getSpeakers().get(2).getVideoCount()).isEqualTo(2);
        assertThat(directory.hasLetter("A")).isTrue();
        assertThat(directory.hasLetter("Ø")).isTrue();
        assertThat(directory.hasLetter("B")).isFalse();
    }

    @Test
    void speakerDirectory_letter_showsOnlyThatLetter_ignoringCase() {
        when(videoRepository.findAllByHiddenFalse()).thenReturn(List.of(
                video("Sundhed for alle", event2025, "vid-3", mette, new Speaker("Ali Khan"), new Speaker("anna Holm"))));

        SpeakerDirectory directory = searchService.getSpeakerDirectory("a");

        assertThat(directory.getSelectedLetter()).isEqualTo("A");
        assertThat(directory.getSpeakers()).extracting(SpeakerListItem::getName).containsExactly("Ali Khan", "anna Holm");
        // The other letters still show as available in the filter
        assertThat(directory.hasLetter("M")).isTrue();
    }

    @Test
    void speakerDirectory_withoutVideos_isEmpty() {
        when(videoRepository.findAllByHiddenFalse()).thenReturn(List.of());

        assertThat(searchService.getSpeakerDirectory(null).getSpeakers()).isEmpty();
    }

    @Test
    void speakerDirectory_includesANewProfileWithoutVideos() {
        Speaker lise = new Speaker("Lise Kjær", "Studerende", null, null, null);
        ReflectionTestUtils.setField(lise, "id", 6L);
        ReflectionTestUtils.setField(mette, "id", 7L);
        when(speakerRepository.findAll()).thenReturn(List.of(mette, lise));

        SpeakerDirectory directory = searchService.getSpeakerDirectory(null);

        // Lise is not in any video yet, but is still listed (with 0 videos); Mette is only listed once
        assertThat(directory.getSpeakers()).extracting(SpeakerListItem::getName)
                .containsExactly("Ali Khan", "Lars Jensen", "Lise Kjær", "Mette Hansen");
        assertThat(directory.getSpeakers().get(2).getVideoCount()).isZero();
        assertThat(directory.getSpeakers().get(3).getVideoCount()).isEqualTo(2);
    }

    // --- Verified speakers (blue check mark) ---

    @Test
    void speakerProfile_isVerified_onlyWhenAnAccountIsLinked() {
        ReflectionTestUtils.setField(mette, "id", 7L);
        when(speakerRepository.findById(7L)).thenReturn(java.util.Optional.of(mette));

        assertThat(searchService.getSpeakerProfile(7L).isVerified()).isFalse();

        when(accountRepository.existsBySpeaker(mette)).thenReturn(true);
        assertThat(searchService.getSpeakerProfile(7L).isVerified()).isTrue();
    }

    @Test
    void speakerDirectoryAndSuggestions_markOnlyLinkedSpeakersAsVerified() {
        ReflectionTestUtils.setField(mette, "id", 7L);
        Speaker ali = new Speaker("Ali Khan");
        ReflectionTestUtils.setField(ali, "id", 8L);
        when(videoRepository.findAllByHiddenFalse()).thenReturn(List.of(
                video("Sundhed for alle", event2025, "vid-3", mette, ali)));
        when(accountRepository.findBySpeakerIsNotNull()).thenReturn(List.of(linkedAccount(mette)));

        assertThat(searchService.getSpeakerDirectory(null).getSpeakers())
                .extracting(SpeakerListItem::getName, SpeakerListItem::isVerified)
                .containsExactly(org.assertj.core.groups.Tuple.tuple("Ali Khan", false),
                        org.assertj.core.groups.Tuple.tuple("Mette Hansen", true));
        assertThat(searchService.searchSpeakers("a"))
                .extracting(SpeakerSuggestion::getName, SpeakerSuggestion::isVerified)
                .containsExactly(org.assertj.core.groups.Tuple.tuple("Ali Khan", false),
                        org.assertj.core.groups.Tuple.tuple("Mette Hansen", true));
    }

    private static Account linkedAccount(Speaker speaker) {
        Account account = new Account("mette@example.dk", "Mette", "hash", Role.USER);
        account.markEmailVerified(java.time.LocalDateTime.now());
        account.linkToSpeaker(speaker);
        return account;
    }
}
