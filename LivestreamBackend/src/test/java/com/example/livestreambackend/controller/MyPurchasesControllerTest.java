package com.example.livestreambackend.controller;

import com.example.livestreambackend.config.SecurityConfig;
import com.example.livestreambackend.dto.SpeakerRef;
import com.example.livestreambackend.dto.ActiveYearPass;
import com.example.livestreambackend.dto.LibraryVideo;
import com.example.livestreambackend.dto.PurchaseOverview;
import com.example.livestreambackend.dto.PurchaseRow;
import com.example.livestreambackend.service.MyPurchasesService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MyPurchasesController.class)
@Import(SecurityConfig.class)
class MyPurchasesControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // Controlleren testes alene: servicen er en mock, så der skal ingen database til.
    @MockitoBean
    private MyPurchasesService myPurchasesService;

    @Test
    void guest_isRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/my-purchases"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        verifyNoInteractions(myPurchasesService);
    }

    @Test
    void user_seesOwnYearPassesAndPurchases() throws Exception {
        LocalDateTime time = LocalDateTime.of(2026, 7, 1, 14, 30);
        PurchaseOverview overview = new PurchaseOverview(
                List.of(new ActiveYearPass(2026, "Folkemødet 2026", "Allinge", new BigDecimal("299.00"), time)),
                List.of(PurchaseRow.ofYearPass(time, "Folkemødet 2026", new BigDecimal("299.00"), 2026),
                        PurchaseRow.ofVideo(time, "Klimadebat", new BigDecimal("49.00"), 7L,
                                "https://cdn.example/klima.jpg", List.of(new SpeakerRef(1L, "Anna Holm"), new SpeakerRef(2L, "Jonas Berg")))));
        when(myPurchasesService.getOverview("mads@example.com")).thenReturn(overview);

        mockMvc.perform(get("/my-purchases").with(user("mads@example.com")))
                .andExpect(status().isOk())
                .andExpect(view().name("my-purchases"))
                .andExpect(content().string(containsString("Folkemødet 2026")))
                .andExpect(content().string(containsString("Klimadebat")))
                .andExpect(content().string(containsString("01-07-2026 14:30")))
                .andExpect(content().string(containsString("49,00 kr.")))
                .andExpect(content().string(containsString("348,00 kr."))) // i alt
                // Speakers column: the video's speakers, a dash for the year pass
                .andExpect(content().string(containsString("<th>Talere</th>")))
                .andExpect(content().string(containsString("class=\"speaker-link\" href=\"/speakers/1\">Anna Holm</a>, <a")))
                .andExpect(content().string(containsString("class=\"speaker-link\" href=\"/speakers/2\">Jonas Berg</a>")))
                .andExpect(content().string(containsString("<td>–</td>")))
                // Each row links to what was bought
                .andExpect(content().string(containsString("href=\"/videos/7/watch\"")))
                .andExpect(content().string(containsString("href=\"/?year=2026\"")));

        // E-mailen kommer fra login, så man kan kun se sine egne køb.
        verify(myPurchasesService).getOverview("mads@example.com");
    }

    @Test
    void user_withNoPurchases_seesEmptyMessages() throws Exception {
        when(myPurchasesService.getOverview("ny@example.com"))
                .thenReturn(new PurchaseOverview(List.of(), List.of()));

        mockMvc.perform(get("/my-purchases").with(user("ny@example.com")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Du har ingen årspas")))
                .andExpect(content().string(containsString("Du har ikke købt noget endnu")))
                .andExpect(content().string(not(containsString("<table"))));
    }

    @Test
    void page_showsNumbers_yearPassTicket_andAllWatchableVideosAsPictures() throws Exception {
        LocalDateTime time = LocalDateTime.of(2026, 7, 1, 14, 30);
        PurchaseOverview overview = new PurchaseOverview(
                List.of(new ActiveYearPass(2026, "Folkemødet 2026", "Allinge", new BigDecimal("299.00"), time)),
                List.of(PurchaseRow.ofYearPass(time, "Folkemødet 2026", new BigDecimal("299.00"), 2026),
                        PurchaseRow.ofVideo(time, "Klimadebat", new BigDecimal("49.00"), 7L,
                                "https://cdn.example/klima.jpg", List.of(new SpeakerRef(1L, "Anna Holm"), new SpeakerRef(2L, "Jonas Berg"))),
                        PurchaseRow.ofVideo(time, "Sundhed", new BigDecimal("39.00"), 8L, null, List.of())),
                List.of(new LibraryVideo(7L, "Klimadebat", List.of(new SpeakerRef(1L, "Anna Holm"), new SpeakerRef(2L, "Jonas Berg")),
                                "Hvem betaler for omstillingen?", 45, "https://cdn.example/klima.jpg", true, 2026, time),
                        new LibraryVideo(8L, "Sundhed", List.of(), null, null, null, true, 2026, time),
                        new LibraryVideo(9L, "Skole", List.of(), null, null, null, true, 2026, null),
                        new LibraryVideo(10L, "Afslutningsdebat", List.of(), null, null, null, false, 2026, null)));
        when(myPurchasesService.getOverview("mads@example.com")).thenReturn(overview);

        mockMvc.perform(get("/my-purchases").with(user("mads@example.com")))
                // Numbers at the top
                .andExpect(content().string(containsString("videoer du kan se")))
                .andExpect(content().string(containsString("aktivt årspas")))
                .andExpect(content().string(containsString("387,00 kr.")))
                // The year pass as a ticket that opens that year
                .andExpect(content().string(containsString("class=\"pass-ticket\" href=\"/?year=2026\"")))
                // Bought videos as pictures that start the player; placeholder without a picture
                .andExpect(content().string(containsString("src=\"https://cdn.example/klima.jpg\"")))
                .andExpect(content().string(containsString("class=\"thumbnail-link\" href=\"/videos/8/watch\"")))
                .andExpect(content().string(containsString("thumbnail-placeholder")))
                // Videos from the year pass are there too, marked as such
                .andExpect(content().string(containsString("Via årspas 2026")))
                .andExpect(content().string(containsString("href=\"/videos/9/watch\"")))
                // Not uploaded yet: opens the details page instead of the player
                .andExpect(content().string(containsString("class=\"thumbnail-link\" href=\"/videos/10\"")))
                .andExpect(content().string(containsString("kommer snart")))
                // Like the front page: speakers link to their profiles, plus description and length
                .andExpect(content().string(containsString("class=\"speaker-link\" href=\"/speakers/2\">Jonas Berg</a>")))
                .andExpect(content().string(containsString("Hvem betaler for omstillingen?")))
                .andExpect(content().string(containsString("class=\"duration-badge\"><span aria-hidden=\"true\">45:00</span>")))
                // The purchase history is folded in
                .andExpect(content().string(containsString("Købshistorik")))
                .andExpect(content().string(containsString("(3 køb)")));
    }

    @Test
    void noWatchableVideos_hasNoVideoSection() throws Exception {
        LocalDateTime time = LocalDateTime.of(2026, 7, 1, 14, 30);
        when(myPurchasesService.getOverview("mads@example.com")).thenReturn(new PurchaseOverview(
                List.of(new ActiveYearPass(2026, "Folkemødet 2026", "Allinge", new BigDecimal("299.00"), time)),
                List.of(PurchaseRow.ofYearPass(time, "Folkemødet 2026", new BigDecimal("299.00"), 2026))));

        mockMvc.perform(get("/my-purchases").with(user("mads@example.com")))
                .andExpect(content().string(not(containsString("Dine videoer"))))
                .andExpect(content().string(containsString("Dine årspas")));
    }
}
