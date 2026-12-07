package com.example.livestreambackend.controller;

import com.example.livestreambackend.config.SecurityConfig;
import com.example.livestreambackend.dto.ActiveYearPass;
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
                        PurchaseRow.ofVideo(time, "Klimadebat", new BigDecimal("49.00"), 7L)));
        when(myPurchasesService.getOverview("mads@example.com")).thenReturn(overview);

        mockMvc.perform(get("/my-purchases").with(user("mads@example.com")))
                .andExpect(status().isOk())
                .andExpect(view().name("my-purchases"))
                .andExpect(content().string(containsString("Folkemødet 2026")))
                .andExpect(content().string(containsString("Klimadebat")))
                .andExpect(content().string(containsString("01-07-2026 14:30")))
                .andExpect(content().string(containsString("49,00 kr.")))
                .andExpect(content().string(containsString("348,00 kr."))) // i alt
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
}
