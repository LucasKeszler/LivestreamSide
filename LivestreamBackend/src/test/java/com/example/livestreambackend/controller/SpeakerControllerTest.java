package com.example.livestreambackend.controller;

import com.example.livestreambackend.config.SecurityConfig;
import com.example.livestreambackend.dto.ClaimState;
import com.example.livestreambackend.dto.SpeakerListItem;
import com.example.livestreambackend.dto.SpeakerDirectory;
import com.example.livestreambackend.dto.SpeakerProfile;
import com.example.livestreambackend.dto.SpeakerRef;
import com.example.livestreambackend.dto.SpeakerYear;
import com.example.livestreambackend.dto.VideoAccess;
import com.example.livestreambackend.dto.VideoSearchResult;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.service.PurchaseService;
import com.example.livestreambackend.service.SpeakerAccountService;
import com.example.livestreambackend.service.VideoSearchService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.stringContainsInOrder;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SpeakerController.class)
@Import(SecurityConfig.class)
class SpeakerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VideoSearchService videoSearchService;

    @MockitoBean
    private PurchaseService purchaseService;

    @MockitoBean
    private SpeakerAccountService speakerAccountService;

    @BeforeEach
    void setUp() {
        when(purchaseService.getVideoAccess(any())).thenReturn(VideoAccess.none());
        when(speakerAccountService.getClaimState(any(), any())).thenReturn(ClaimState.HIDDEN);
    }

    private static VideoSearchResult video(Long id, Long eventId, String title, int year) {
        return new VideoSearchResult(id, eventId, title, year, "Folkemødet " + year,
                List.of(new SpeakerRef(1L, "Anna Holm"), new SpeakerRef(2L, "Jonas Berg")),
                new BigDecimal("49.00"), true, null);
    }

    private static SpeakerProfile anna(String photoUrl) {
        return anna(photoUrl, false);
    }

    private static SpeakerProfile anna(String photoUrl, boolean verified) {
        return new SpeakerProfile(1L, "Anna Holm", "Klimaforsker, Københavns Universitet", "Forsker i klimaøkonomi.",
                photoUrl, List.of(
                new SpeakerYear(2025, "Folkemødet 2025", List.of(video(1L, 10L, "Klimadebat", 2025))),
                new SpeakerYear(2024, "Folkemødet 2024", List.of(video(5L, 20L, "Bornholm som grøn ø", 2024)))), verified);
    }

    @Test
    void profile_isPublic_andShowsNameRoleBioAndNumbers() throws Exception {
        when(videoSearchService.getSpeakerProfile(1L)).thenReturn(anna(null));

        mockMvc.perform(get("/speakers/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("speaker"))
                .andExpect(content().string(containsString("Anna Holm")))
                // Only the name: the age is not shown
                .andExpect(content().string(containsString(">Anna Holm</span></h1>")))
                .andExpect(content().string(not(containsString("Anna Holm, 21"))))
                .andExpect(content().string(containsString("Klimaforsker, Københavns Universitet")))
                .andExpect(content().string(containsString("Forsker i klimaøkonomi.")))
                .andExpect(content().string(stringContainsInOrder("Videoer", "2", "Folkemøder", "2",
                        "Første gang", "2024", "Senest", "2025")));
    }

    @Test
    void profile_showsBlueCheckMark_onlyForAVerifiedSpeaker() throws Exception {
        when(videoSearchService.getSpeakerProfile(1L)).thenReturn(anna(null));
        mockMvc.perform(get("/speakers/1"))
                .andExpect(content().string(not(containsString("verified-check"))));

        when(videoSearchService.getSpeakerProfile(1L)).thenReturn(anna(null, true));
        mockMvc.perform(get("/speakers/1"))
                .andExpect(content().string(stringContainsInOrder("<h1", "Anna Holm", "verified-check",
                        "aria-label=\"Verificeret taler\"", "</h1>")));
    }

    @Test
    void hoverCard_showsBlueCheckMark_forAVerifiedSpeaker() throws Exception {
        when(videoSearchService.getSpeakerProfile(1L)).thenReturn(anna(null, true));
        mockMvc.perform(get("/speakers/1").param("card", ""))
                .andExpect(content().string(stringContainsInOrder("Anna Holm", "verified-check")));
    }

    @Test
    void speakerList_showsBlueCheckMark_onlyOnVerifiedSpeakers() throws Exception {
        when(videoSearchService.getSpeakerDirectory(null)).thenReturn(directory(null,
                new SpeakerListItem(1L, "Anna Holm", "", null, 2, true),
                new SpeakerListItem(2L, "Jonas Berg", "", null, 1, false)));

        String html = mockMvc.perform(get("/speakers")).andReturn().getResponse().getContentAsString();
        org.assertj.core.api.Assertions.assertThat(html.split("verified-check\"", -1)).hasSize(2);
        org.assertj.core.api.Assertions.assertThat(html.indexOf("verified-check"))
                .isBetween(html.indexOf("Anna Holm"), html.indexOf("Jonas Berg"));
    }

    @Test
    void profile_showsDefaultPicture_withoutPhoto_andThePhotoWhenThereIsOne() throws Exception {
        when(videoSearchService.getSpeakerProfile(1L)).thenReturn(anna(null));
        mockMvc.perform(get("/speakers/1"))
                .andExpect(content().string(containsString("speaker-card-default")));

        when(videoSearchService.getSpeakerProfile(1L)).thenReturn(anna("https://cdn.example/anna.jpg"));
        mockMvc.perform(get("/speakers/1"))
                .andExpect(content().string(containsString("src=\"https://cdn.example/anna.jpg\"")))
                .andExpect(content().string(not(containsString("speaker-card-default"))));
    }

    @Test
    void profile_listsTheVideosByYear_newestFirst_withYearBadges() throws Exception {
        when(videoSearchService.getSpeakerProfile(1L)).thenReturn(anna(null));

        mockMvc.perform(get("/speakers/1"))
                .andExpect(content().string(stringContainsInOrder("Folkemødet 2025", "Klimadebat",
                        "Folkemødet 2024", "Bornholm som grøn ø")))
                .andExpect(content().string(containsString("href=\"#year-2025\"")))
                .andExpect(content().string(containsString("id=\"year-2024\"")))
                // The other speakers in a video link to their own profile
                .andExpect(content().string(containsString("href=\"/speakers/2\"")));
    }

    @Test
    void guest_seesLocks_andTheVideosLinkToTheDetailsPage() throws Exception {
        when(videoSearchService.getSpeakerProfile(1L)).thenReturn(anna(null));

        mockMvc.perform(get("/speakers/1"))
                .andExpect(content().string(containsString("class=\"lock-badge lock-badge-buyable\"")))
                .andExpect(content().string(containsString("href=\"/videos/1\"")));
    }

    @Test
    @WithMockUser(username = "kunde@example.com")
    void boughtVideo_hasNoLock_andLinksToThePlayer() throws Exception {
        when(videoSearchService.getSpeakerProfile(1L)).thenReturn(anna(null));
        when(purchaseService.getVideoAccess("kunde@example.com"))
                .thenReturn(new VideoAccess(false, Set.of(1L), Set.of()));

        mockMvc.perform(get("/speakers/1"))
                .andExpect(content().string(containsString("href=\"/videos/1/watch\"")))
                .andExpect(content().string(containsString("href=\"/videos/5\"")));
    }

    @Test
    void speakerWithoutVideos_showsAMessage() throws Exception {
        when(videoSearchService.getSpeakerProfile(3L)).thenReturn(
                new SpeakerProfile(3L, "Peter Skov", "", null, null, List.of(), false));

        mockMvc.perform(get("/speakers/3"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Der er ingen videoer med denne taler endnu.")));
    }

    @Test
    void unknownSpeaker_gives404() throws Exception {
        when(videoSearchService.getSpeakerProfile(99L)).thenThrow(new NotFoundException("Taleren findes ikke"));

        mockMvc.perform(get("/speakers/99"))
                .andExpect(status().isNotFound());
    }

    // --- All speakers ("Talere" page) ---

    private static SpeakerDirectory directory(String selected, SpeakerListItem... speakers) {
        return new SpeakerDirectory(Set.of("A", "J"), selected, List.of(speakers));
    }

    @Test
    void speakerList_isPublic_andEachSpeakerLinksToTheProfile() throws Exception {
        when(videoSearchService.getSpeakerDirectory(null)).thenReturn(directory(null,
                new SpeakerListItem(1L, "Anna Holm", "Klimaforsker", null, 2, false),
                new SpeakerListItem(2L, "Jonas Berg", "", "https://cdn.example/jonas.jpg", 1, false)));

        mockMvc.perform(get("/speakers"))
                .andExpect(status().isOk())
                .andExpect(view().name("speakers"))
                .andExpect(content().string(stringContainsInOrder("Anna Holm", "Klimaforsker", "2 videoer",
                        ">Jonas Berg<", "1 video")))
                .andExpect(content().string(containsString("href=\"/speakers/1\"")))
                .andExpect(content().string(containsString("src=\"https://cdn.example/jonas.jpg\"")))
                .andExpect(content().string(containsString("speaker-tile-default")));
    }

    @Test
    void letterFilter_linksLettersWithSpeakers_andGreysOutTheOthers() throws Exception {
        when(videoSearchService.getSpeakerDirectory(null)).thenReturn(directory(null,
                new SpeakerListItem(1L, "Anna Holm", "", null, 1, false)));

        mockMvc.perform(get("/speakers"))
                .andExpect(content().string(containsString("href=\"/speakers?letter=J\"")))
                .andExpect(content().string(not(containsString("href=\"/speakers?letter=B\""))))
                .andExpect(content().string(containsString("class=\"is-empty\"")))
                .andExpect(content().string(containsString("Æ")))
                // "Alle" is chosen when there is no letter
                .andExpect(content().string(matchesPattern("(?s).*<a(?=[^>]*is-selected)[^>]*aria-current=\"page\"[^>]*>Alle<.*")));
    }

    @Test
    void letter_isPassedToTheService_andShownAsChosen() throws Exception {
        when(videoSearchService.getSpeakerDirectory("J")).thenReturn(directory("J",
                new SpeakerListItem(2L, "Jonas Berg", "", null, 1, false)));

        mockMvc.perform(get("/speakers").param("letter", "J"))
                .andExpect(content().string(containsString("Talere – J")))
                .andExpect(content().string(matchesPattern("(?s).*<a(?=[^>]*is-selected)[^>]*aria-current=\"page\"[^>]*>J<.*")));
    }

    @Test
    void speakerList_withoutSpeakers_showsAMessage() throws Exception {
        when(videoSearchService.getSpeakerDirectory(null)).thenReturn(directory(null));
        when(videoSearchService.getSpeakerDirectory("B")).thenReturn(directory("B"));

        mockMvc.perform(get("/speakers"))
                .andExpect(content().string(containsString("Der er ingen talere endnu.")));
        mockMvc.perform(get("/speakers").param("letter", "B"))
                .andExpect(content().string(containsString("Ingen talere på B.")));
    }

    @Test
    void header_hasTalereLink_betweenVideoerAndTheLoginLinks() throws Exception {
        when(videoSearchService.getSpeakerDirectory(null)).thenReturn(directory(null));

        mockMvc.perform(get("/speakers"))
                .andExpect(content().string(stringContainsInOrder(">Videoer</a>", "href=\"/speakers\">Talere</a>",
                        "Log ind")));
    }

    @Test
    @WithMockUser(username = "kunde@example.com")
    void header_showsTalereBeforeMineKoeb() throws Exception {
        when(videoSearchService.getSpeakerDirectory(null)).thenReturn(directory(null));

        mockMvc.perform(get("/speakers"))
                .andExpect(content().string(stringContainsInOrder(">Videoer</a>", ">Talere</a>", ">Mine køb</a>")));
    }

    @Test
    void speakerWithoutVideos_isListed_withIngenVideoerEndnu() throws Exception {
        when(videoSearchService.getSpeakerDirectory(null)).thenReturn(directory(null,
                new SpeakerListItem(6L, "Lise Kjær", "Studerende", null, 0, false)));

        mockMvc.perform(get("/speakers"))
                .andExpect(content().string(containsString("Lise Kjær")))
                .andExpect(content().string(containsString("Ingen videoer endnu")))
                .andExpect(content().string(containsString("href=\"/speakers/6\"")));
    }

    @Test
    void card_isPublic_andReturnsOnlyTheSmallHoverCard() throws Exception {
        when(videoSearchService.getSpeakerProfile(1L)).thenReturn(anna(null));

        mockMvc.perform(get("/speakers/1").param("card", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("fragments/speaker-hovercard :: card"))
                .andExpect(content().string(containsString("speaker-hovercard-inner")))
                .andExpect(content().string(containsString("Anna Holm")))
                .andExpect(content().string(containsString("Klimaforsker, Københavns Universitet")))
                .andExpect(content().string(containsString("speaker-hovercard-default")))
                .andExpect(content().string(stringContainsInOrder("Videoer", "2", "Folkemøder", "2",
                        "Første gang", "2024", "Senest", "2025")))
                // Only the card – no header, footer or bio
                .andExpect(content().string(not(containsString("<header"))))
                .andExpect(content().string(not(containsString("Forsker i klimaøkonomi."))));
    }

    @Test
    void card_showsThePhoto_whenThereIsOne() throws Exception {
        when(videoSearchService.getSpeakerProfile(1L)).thenReturn(anna("https://cdn.example/anna.jpg"));

        mockMvc.perform(get("/speakers/1").param("card", ""))
                .andExpect(content().string(containsString("src=\"https://cdn.example/anna.jpg\"")))
                .andExpect(content().string(not(containsString("speaker-hovercard-default"))));
    }

    @Test
    void card_forUnknownSpeaker_gives404() throws Exception {
        when(videoSearchService.getSpeakerProfile(99L)).thenThrow(new NotFoundException("Taleren findes ikke"));

        mockMvc.perform(get("/speakers/99").param("card", ""))
                .andExpect(status().isNotFound());
    }

    @Test
    void everyPage_loadsTheHoverCardScript() throws Exception {
        when(videoSearchService.getSpeakerProfile(1L)).thenReturn(anna(null));

        mockMvc.perform(get("/speakers/1"))
                .andExpect(content().string(containsString("/js/speaker-card.js")));
    }

    // ---------- "Er det dig? Gør krav på profilen" (user story C) ----------

    @Test
    void guest_onFreeProfile_isAskedToLogInToClaimIt() throws Exception {
        when(videoSearchService.getSpeakerProfile(1L)).thenReturn(anna(null));
        when(speakerAccountService.getClaimState(null, 1L)).thenReturn(ClaimState.LOGIN_REQUIRED);

        mockMvc.perform(get("/speakers/1"))
                .andExpect(content().string(containsString("Log ind for at gøre krav på profilen")))
                .andExpect(content().string(containsString("href=\"/speakers/1/claim\"")));
    }

    @Test
    @WithMockUser(username = "per@example.com")
    void verifiedUser_seesTheClaimButton() throws Exception {
        when(videoSearchService.getSpeakerProfile(1L)).thenReturn(anna(null));
        when(speakerAccountService.getClaimState("per@example.com", 1L)).thenReturn(ClaimState.CAN_CLAIM);

        mockMvc.perform(get("/speakers/1"))
                .andExpect(content().string(containsString("Gør krav på profilen</a>")));
    }

    @Test
    @WithMockUser(username = "anna@example.com")
    void owner_isToldItIsTheirProfile() throws Exception {
        when(videoSearchService.getSpeakerProfile(1L)).thenReturn(anna(null));
        when(speakerAccountService.getClaimState("anna@example.com", 1L)).thenReturn(ClaimState.OWN_PROFILE);

        mockMvc.perform(get("/speakers/1"))
                .andExpect(content().string(containsString("Det er din profil")))
                .andExpect(content().string(not(containsString("Gør krav på profilen</a>"))));
    }

    @Test
    void linkedProfile_showsNoClaimBox() throws Exception {
        when(videoSearchService.getSpeakerProfile(1L)).thenReturn(anna(null));

        mockMvc.perform(get("/speakers/1"))
                .andExpect(content().string(not(containsString("class=\"claim-box\""))));
    }
}
