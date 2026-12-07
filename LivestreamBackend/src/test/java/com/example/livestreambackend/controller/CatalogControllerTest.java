package com.example.livestreambackend.controller;

import com.example.livestreambackend.config.SecurityConfig;
import com.example.livestreambackend.dto.SpeakerRef;
import com.example.livestreambackend.dto.CatalogPage;
import com.example.livestreambackend.dto.CatalogVideo;
import com.example.livestreambackend.dto.VideoAccess;
import com.example.livestreambackend.dto.YearVideoGroup;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.service.NotificationService;
import com.example.livestreambackend.service.PurchaseService;
import com.example.livestreambackend.service.VideoCatalogService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.stringContainsInOrder;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CatalogController.class)
@Import(SecurityConfig.class)
class CatalogControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // Controlleren testes alene: servicen er en mock, så der skal ingen database til.
    @MockitoBean
    private VideoCatalogService videoCatalogService;

    @MockitoBean
    private PurchaseService purchaseService;

    // Makes NotificationAdvice count unread notifications (0 unless a test says otherwise)
    @MockitoBean
    private NotificationService notificationService;

    @BeforeEach
    void noAccessByDefault() {
        when(purchaseService.getVideoAccess(any())).thenReturn(VideoAccess.none());
    }

    private static CatalogVideo video(Long id, String title, String speaker, String price) {
        return new CatalogVideo(id, title, "Beskrivelse", speaker == null ? List.of() : List.of(new SpeakerRef(id + 100, speaker)), 45,
                new BigDecimal(price), null, true);
    }

    /**
     * 2026 (event 1) is selected and has two videos; 2025 only has a button.
     */
    private static CatalogPage page2026() {
        return new CatalogPage(List.of(2026, 2025),
                new YearVideoGroup(1L, 2026, "Folkemødet 2026", "Allinge", new BigDecimal("299.00"), List.of(
                        video(11L, "Klimadebat", "Mette Hansen", "49.00"),
                        video(12L, "Sundhed", null, "49.00"))));
    }

    @Test
    @WithMockUser(username = "kunde@example.com")
    void boughtVideo_isShownFirst() throws Exception {
        when(videoCatalogService.getCatalogPage(null)).thenReturn(page2026());
        when(purchaseService.getVideoAccess("kunde@example.com"))
                .thenReturn(new VideoAccess(false, Set.of(12L), Set.of()));

        mockMvc.perform(get("/"))
                .andExpect(content().string(stringContainsInOrder(">Sundhed<", ">Klimadebat<")));
    }

    // --- One year at a time ---

    @Test
    void catalog_isPublicForGuests_andShowsTheNewestYear() throws Exception {
        when(videoCatalogService.getCatalogPage(null)).thenReturn(page2026());

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(content().string(stringContainsInOrder("Folkemødet Allinge 2026", "Klimadebat", "Mette Hansen")))
                .andExpect(content().string(containsString("299,00 kr.")));
    }

    @Test
    void yearButtons_linkToEachYear_andTheShownYearIsSelected() throws Exception {
        when(videoCatalogService.getCatalogPage(null)).thenReturn(page2026());

        mockMvc.perform(get("/"))
                .andExpect(content().string(containsString("href=\"/?year=2026\"")))
                .andExpect(content().string(containsString("href=\"/?year=2025\"")))
                // Only the shown year is marked as the current one
                .andExpect(content().string(matchesPattern("(?s).*class=\"button\"\\s+href=\"/\\?year=2026\" aria-current=\"page\".*")))
                .andExpect(content().string(matchesPattern("(?s).*class=\"button button-secondary\"\\s+href=\"/\\?year=2025\">.*")));
    }

    @Test
    void yearParameter_isPassedToTheService() throws Exception {
        when(videoCatalogService.getCatalogPage(2025)).thenReturn(new CatalogPage(List.of(2026, 2025),
                new YearVideoGroup(2L, 2025, "Folkemødet 2025", "Allinge", new BigDecimal("249.00"),
                        List.of(video(21L, "Skole", "Ali Khan", "39.00")))));

        mockMvc.perform(get("/").param("year", "2025"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Folkemødet Allinge 2025")))
                .andExpect(content().string(containsString("Skole")))
                .andExpect(content().string(not(containsString("Klimadebat"))))
                .andExpect(content().string(matchesPattern("(?s).*class=\"button\"\\s+href=\"/\\?year=2025\" aria-current=\"page\".*")));
    }

    @Test
    void unknownYear_gives404() throws Exception {
        when(videoCatalogService.getCatalogPage(1999)).thenThrow(new NotFoundException("Der er ingen videoer fra 1999"));

        mockMvc.perform(get("/").param("year", "1999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void yearThatIsNotANumber_givesBadRequest() throws Exception {
        mockMvc.perform(get("/").param("year", "abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void catalog_worksForLoggedInUsers() throws Exception {
        when(videoCatalogService.getCatalogPage(null)).thenReturn(page2026());

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"));
    }

    // --- Lock on not owned videos, and the year pass ---

    /**
     * Number of lock icons on the page (one per video the user cannot watch).
     */
    private int locksOn(String url) throws Exception {
        String html = mockMvc.perform(get(url)).andReturn().getResponse().getContentAsString();
        return html.split("class=\"lock-badge lock-badge-buyable\"", -1).length - 1;
    }

    @Test
    void guest_seesALockOnEveryVideo_andCardsLinkToTheDetailsPage() throws Exception {
        when(videoCatalogService.getCatalogPage(null)).thenReturn(page2026());

        mockMvc.perform(get("/"))
                .andExpect(content().string(containsString("href=\"/videos/11\"")))
                .andExpect(content().string(not(containsString("/watch"))))
                // No buy buttons on the cards any more – buying starts on the details page
                .andExpect(content().string(not(containsString("/checkout/video/"))));
        assertEquals(2, locksOn("/"));
    }

    @Test
    @WithMockUser(username = "kunde@example.com")
    void boughtVideo_hasNoLock_andLinksToThePlayer_otherVideoStillLocked() throws Exception {
        when(videoCatalogService.getCatalogPage(null)).thenReturn(page2026());
        when(purchaseService.getVideoAccess("kunde@example.com"))
                .thenReturn(new VideoAccess(false, Set.of(11L), Set.of()));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"/videos/11/watch\"")))
                .andExpect(content().string(not(containsString("href=\"/videos/11\""))))
                .andExpect(content().string(containsString("href=\"/videos/12\"")))
                .andExpect(content().string(not(containsString("Se video"))))
                // No buy button on the card (only the "Køb video" label in the lock, shown on hover)
                .andExpect(content().string(not(containsString("class=\"button\">Køb video"))))
                .andExpect(content().string(containsString("/checkout/year-pass/1")));
        assertEquals(1, locksOn("/"));
    }

    @Test
    @WithMockUser(username = "kunde@example.com")
    void boughtVideoNotUploadedYet_hasNoLock_butLinksToTheDetailsPage() throws Exception {
        CatalogVideo comingSoon = new CatalogVideo(11L, "Klimadebat", "Beskrivelse", List.of(), 45,
                new BigDecimal("49.00"), null, false);
        when(videoCatalogService.getCatalogPage(null)).thenReturn(new CatalogPage(List.of(2026),
                new YearVideoGroup(1L, 2026, "Folkemødet 2026", "Allinge", new BigDecimal("299.00"),
                        List.of(comingSoon))));
        when(purchaseService.getVideoAccess("kunde@example.com"))
                .thenReturn(new VideoAccess(false, Set.of(), Set.of(1L)));

        mockMvc.perform(get("/"))
                .andExpect(content().string(containsString("href=\"/videos/11\"")))
                .andExpect(content().string(not(containsString("/watch"))))
                .andExpect(content().string(containsString("(kommer snart)")));
        assertEquals(0, locksOn("/"));
    }

    @Test
    @WithMockUser(username = "kunde@example.com")
    void videoCards_showNoPrice_neitherBoughtNorLocked_itIsOnTheDetailsPage() throws Exception {
        when(videoCatalogService.getCatalogPage(null)).thenReturn(new CatalogPage(List.of(2026),
                new YearVideoGroup(1L, 2026, "Folkemødet 2026", "Allinge", new BigDecimal("299.00"), List.of(
                        video(11L, "Klimadebat", null, "41.00"),
                        video(12L, "Sundhed", null, "42.00")))));
        when(purchaseService.getVideoAccess("kunde@example.com"))
                .thenReturn(new VideoAccess(false, Set.of(11L), Set.of()));

        mockMvc.perform(get("/"))
                .andExpect(content().string(not(containsString("41,00 kr."))))
                // The locked video's price is only shown after clicking it (on the details page)
                .andExpect(content().string(not(containsString("42,00 kr."))));
    }

    @Test
    @WithMockUser(username = "kunde@example.com")
    void yearPass_unlocksAllVideosOfThatYear_andHidesTheYearPassButton() throws Exception {
        when(videoCatalogService.getCatalogPage(null)).thenReturn(page2026());
        when(purchaseService.getVideoAccess("kunde@example.com"))
                .thenReturn(new VideoAccess(false, Set.of(), Set.of(1L)));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/videos/11/watch")))
                .andExpect(content().string(containsString("/videos/12/watch")))
                .andExpect(content().string(containsString("Du har årspas")))
                .andExpect(content().string(not(containsString("/checkout/year-pass/1"))));
        assertEquals(0, locksOn("/"));
    }

    @Test
    @WithMockUser(username = "kunde@example.com")
    void yearPassForAnotherYear_doesNotCoverThisYear() throws Exception {
        when(videoCatalogService.getCatalogPage(null)).thenReturn(page2026());
        when(purchaseService.getVideoAccess("kunde@example.com"))
                .thenReturn(new VideoAccess(false, Set.of(), Set.of(2L))); // year pass for 2025 (event 2)

        mockMvc.perform(get("/"))
                .andExpect(content().string(not(containsString("/watch"))))
                .andExpect(content().string(containsString("/checkout/year-pass/1")));
        assertEquals(2, locksOn("/"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void admin_seesNoLocksAndNoBuyButtons() throws Exception {
        when(videoCatalogService.getCatalogPage(null)).thenReturn(page2026());
        when(purchaseService.getVideoAccess(any())).thenReturn(VideoAccess.admin());

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/videos/11/watch")))
                .andExpect(content().string(not(containsString("/checkout/"))))
                // Admin never buys anything, so the header has no "Mine køb"
                .andExpect(content().string(not(containsString("/my-purchases"))));
        assertEquals(0, locksOn("/"));
    }

    @Test
    @WithMockUser(username = "kunde@example.com")
    void customer_seesMyPurchasesInTheHeader() throws Exception {
        when(videoCatalogService.getCatalogPage(null)).thenReturn(page2026());

        mockMvc.perform(get("/"))
                .andExpect(content().string(containsString("/my-purchases")));
    }

    // --- Profile menu in the top right corner ---

    @Test
    @WithMockUser(username = "kunde@example.com")
    void customer_hasProfileIconWithInitial_andMenuWithOwnPagesAndLogout() throws Exception {
        when(videoCatalogService.getCatalogPage(null)).thenReturn(page2026());

        mockMvc.perform(get("/"))
                .andExpect(content().string(containsString("class=\"profile-menu\"")))
                .andExpect(content().string(containsString("aria-label=\"Profilmenu\"")))
                // First letter of the name; a mock user has no name, so the e-mail is used
                .andExpect(content().string(containsString("class=\"profile-avatar\" aria-hidden=\"true\">K</span>")))
                .andExpect(content().string(stringContainsInOrder(
                        "class=\"profile-dropdown\"", "kunde@example.com", ">Mine køb</a>", "/test-mailbox", ">Log ud</button>")))
                .andExpect(content().string(not(containsString("/admin/sales"))));
    }

    @Test
    @WithMockUser(username = "admin@example.com", roles = "ADMIN")
    void admin_profileMenuHasTheAdminPages_butNoMyPurchases() throws Exception {
        when(videoCatalogService.getCatalogPage(null)).thenReturn(page2026());
        when(purchaseService.getVideoAccess(any())).thenReturn(VideoAccess.admin());

        mockMvc.perform(get("/"))
                .andExpect(content().string(stringContainsInOrder(
                        "class=\"profile-dropdown\"", "/admin/videos", "/admin/events", "/admin/speakers", "/admin/sales", ">Log ud</button>")))
                .andExpect(content().string(not(containsString("/my-purchases"))));
    }

    @Test
    void guest_hasNoProfileIcon_butLoginAndRegister() throws Exception {
        when(videoCatalogService.getCatalogPage(null)).thenReturn(page2026());

        mockMvc.perform(get("/"))
                .andExpect(content().string(not(containsString("class=\"profile-menu\""))))
                .andExpect(content().string(containsString(">Log ind</a>")))
                .andExpect(content().string(containsString(">Opret konto</a>")));
    }

    // --- Video cards ---

    @Test
    void videoCard_showsTitleSpeakersAndThumbnail_butNoPrice() throws Exception {
        CatalogVideo klimadebat = new CatalogVideo(1L, "Klimadebat", "Beskrivelse",
                List.of(new SpeakerRef(3L, "Ali Khan"), new SpeakerRef(4L, "Mette Hansen")), 55, new BigDecimal("39.50"),
                "https://cdn.example.com/klima.jpg", true);
        when(videoCatalogService.getCatalogPage(null)).thenReturn(new CatalogPage(List.of(2026),
                new YearVideoGroup(1L, 2026, "Folkemødet 2026", "Allinge", new BigDecimal("299.00"),
                        List.of(klimadebat))));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Klimadebat")))
                // Each speaker name opens the speaker's profile
                .andExpect(content().string(containsString("class=\"speaker-link\" href=\"/speakers/3\">Ali Khan</a>, <a")))
                .andExpect(content().string(containsString("class=\"speaker-link\" href=\"/speakers/4\">Mette Hansen</a>")))
                .andExpect(content().string(containsString("src=\"https://cdn.example.com/klima.jpg\"")))
                .andExpect(content().string(not(containsString("39,50 kr."))));
    }

    @Test
    void videoCard_showsSpeakersViewsAndUploadTime_likeYouTube() throws Exception {
        CatalogVideo klimadebat = new CatalogVideo(1L, "Klimadebat", "Beskrivelse",
                List.of(new SpeakerRef(3L, "Ali Khan"), new SpeakerRef(4L, "Mette Hansen")), 55, new BigDecimal("39.50"),
                null, true, 1_243, LocalDateTime.now().minusWeeks(33).minusHours(1));
        CatalogVideo oneSpeaker = new CatalogVideo(2L, "Unge og demokrati", "Beskrivelse",
                List.of(new SpeakerRef(5L, "Peter Skov")), 30, new BigDecimal("39.00"),
                null, true, 1, LocalDateTime.now().minusDays(1).minusHours(1));
        when(videoCatalogService.getCatalogPage(null)).thenReturn(new CatalogPage(List.of(2026),
                new YearVideoGroup(1L, 2026, "Folkemødet 2026", "Allinge", new BigDecimal("299.00"),
                        List.of(klimadebat, oneSpeaker))));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(stringContainsInOrder(
                        "Talere:", "Ali Khan", "Mette Hansen", "•", "1,2 t. visninger", "•", "for 33 uger siden")))
                .andExpect(content().string(stringContainsInOrder(
                        "Taler:", "Peter Skov", "•", "1 visning", "•", "for 1 dag siden")));
    }

    @Test
    void comingSoon_showsNoViewsOrUploadTime() throws Exception {
        CatalogVideo comingSoon = new CatalogVideo(11L, "Klimadebat", "Beskrivelse",
                List.of(new SpeakerRef(3L, "Ali Khan")), 45, new BigDecimal("49.00"), null, false, 0, null);
        when(videoCatalogService.getCatalogPage(null)).thenReturn(new CatalogPage(List.of(2026),
                new YearVideoGroup(1L, 2026, "Folkemødet 2026", "Allinge", new BigDecimal("299.00"), List.of(comingSoon))));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Taler:")))
                .andExpect(content().string(not(containsString("class=\"video-stats-views\""))))
                .andExpect(content().string(not(containsString("<time"))));
    }

    @Test
    void videoCard_withoutThumbnail_showsPlaceholder() throws Exception {
        when(videoCatalogService.getCatalogPage(null)).thenReturn(page2026());

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Intet billede til Klimadebat")));
    }

    @Test
    void yearWithoutVideos_showsMessage() throws Exception {
        when(videoCatalogService.getCatalogPage(null)).thenReturn(new CatalogPage(List.of(2026),
                new YearVideoGroup(1L, 2026, "Folkemødet 2026", "Allinge", new BigDecimal("299.00"), List.of())));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Der er ikke lagt videoer op fra dette år endnu.")));
    }

    @Test
    void noEvents_showsMessage() throws Exception {
        when(videoCatalogService.getCatalogPage(null)).thenReturn(CatalogPage.empty());

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Der er ingen videoer endnu.")))
                .andExpect(content().string(not(containsString("Vælg år"))));
    }

    // --- "Alle videoer" ---

    @Test
    void allVideosButton_standsLeftOfTheYears_andLinksToAll() throws Exception {
        when(videoCatalogService.getCatalogPage(null)).thenReturn(page2026());

        mockMvc.perform(get("/"))
                .andExpect(content().string(stringContainsInOrder(">Alle videoer<", "href=\"/?year=2026\"", "href=\"/?year=2025\"")))
                .andExpect(content().string(matchesPattern("(?s).*class=\"button button-secondary\"\\s+href=\"/\\?all=true\">.*")));
    }

    @Test
    void allParameter_showsEveryYear_andSelectsTheAllButton() throws Exception {
        when(videoCatalogService.getAllVideosPage()).thenReturn(CatalogPage.all(List.of(2026, 2025), List.of(
                new YearVideoGroup(1L, 2026, "Folkemødet 2026", "Allinge", new BigDecimal("299.00"),
                        List.of(video(11L, "Klimadebat", "Mette Hansen", "49.00"))),
                new YearVideoGroup(2L, 2025, "Folkemødet 2025", "Allinge", new BigDecimal("249.00"),
                        List.of(video(21L, "Skole", "Ali Khan", "39.00"))))));

        mockMvc.perform(get("/").param("all", "true"))
                .andExpect(status().isOk())
                .andExpect(content().string(stringContainsInOrder("Folkemødet Allinge 2026", "Klimadebat", "Folkemødet Allinge 2025", "Skole")))
                .andExpect(content().string(matchesPattern("(?s).*class=\"button\"\\s+href=\"/\\?all=true\" aria-current=\"page\".*")))
                .andExpect(content().string(matchesPattern("(?s).*class=\"button button-secondary\"\\s+href=\"/\\?year=2026\">.*")));
    }

    @Test
    void videoCards_haveNoDescription_itIsOnlyOnTheDetailsPage() throws Exception {
        when(videoCatalogService.getCatalogPage(null)).thenReturn(page2026());

        mockMvc.perform(get("/"))
                .andExpect(content().string(containsString("Klimadebat")))
                .andExpect(content().string(not(containsString(">Beskrivelse<"))))
                .andExpect(content().string(not(containsString("class=\"description\""))));
    }

    @Test
    void videoCards_showTheLengthInTheCornerOfThePicture_likeYouTube() throws Exception {
        when(videoCatalogService.getCatalogPage(null)).thenReturn(page2026());

        mockMvc.perform(get("/"))
                // Inside the picture link, after the picture: "45:00" for 45 minutes
                .andExpect(content().string(matchesPattern("(?s).*class=\"thumbnail-link\".*class=\"duration-badge\"><span aria-hidden=\"true\">45:00</span>.*</a>\\s*<h3><span>Klimadebat</span>.*")))
                // No longer under the video
                .andExpect(content().string(not(containsString("· 45 min."))));
    }

    @Test
    void lockedVideo_showsKoebVideoOnHover_insteadOfTheLock() throws Exception {
        when(videoCatalogService.getCatalogPage(null)).thenReturn(page2026());

        // One "Køb video" label inside each lock (shown with CSS while the mouse is over the picture)
        String html = mockMvc.perform(get("/")).andReturn().getResponse().getContentAsString();
        assertEquals(2, html.split("<span class=\"lock-badge-buy\" aria-hidden=\"true\">Køb video</span>", -1).length - 1);
    }

    @Test
    void comingSoon_standsToTheRightOfTheTitle() throws Exception {
        CatalogVideo comingSoon = new CatalogVideo(11L, "Klimadebat", "Beskrivelse", List.of(), 45,
                new BigDecimal("49.00"), null, false);
        when(videoCatalogService.getCatalogPage(null)).thenReturn(new CatalogPage(List.of(2026),
                new YearVideoGroup(1L, 2026, "Folkemødet 2026", "Allinge", new BigDecimal("299.00"), List.of(comingSoon))));

        mockMvc.perform(get("/"))
                .andExpect(content().string(containsString(
                        "<h3><span>Klimadebat</span> <span class=\"coming-soon\">(kommer snart)</span></h3>")));
    }

    // ---------- Notifications: red dot on the profile icon and on "Notifikationer" ----------

    @Test
    @WithMockUser(username = "kunde@example.com")
    void noUnreadNotifications_noRedDot_butTheMenuHasNotifikationer() throws Exception {
        when(videoCatalogService.getCatalogPage(null)).thenReturn(page2026());

        mockMvc.perform(get("/"))
                .andExpect(content().string(containsString("href=\"/notifications\"")))
                .andExpect(content().string(not(containsString("class=\"notification-badge"))));
    }

    @Test
    @WithMockUser(username = "kunde@example.com")
    void unreadNotifications_showTheNumber_onTheIconAndInTheMenu() throws Exception {
        when(videoCatalogService.getCatalogPage(null)).thenReturn(page2026());
        when(notificationService.countUnread("kunde@example.com")).thenReturn(2L);

        mockMvc.perform(get("/"))
                .andExpect(content().string(containsString("aria-label=\"Profilmenu, 2 nye\"")))
                .andExpect(content().string(stringContainsInOrder(
                        "notification-badge profile-badge", ">2</span>",
                        ">Notifikationer", "class=\"notification-badge\">2</span>")));
    }

    @Test
    @WithMockUser(username = "kunde@example.com")
    void manyUnreadNotifications_showNinePlus() throws Exception {
        when(videoCatalogService.getCatalogPage(null)).thenReturn(page2026());
        when(notificationService.countUnread("kunde@example.com")).thenReturn(12L);

        mockMvc.perform(get("/"))
                .andExpect(content().string(containsString(">9+</span>")));
    }
}
