package com.example.livestreambackend.controller;

import com.example.livestreambackend.config.SecurityConfig;
import com.example.livestreambackend.dto.CheckoutSummary;
import com.example.livestreambackend.exception.AlreadyPurchasedException;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.model.Purchase;
import com.example.livestreambackend.service.CheckoutService;
import com.example.livestreambackend.service.PurchaseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CheckoutController.class)
@Import(SecurityConfig.class)
class CheckoutControllerTest {

    private static final String EMAIL = "mads@example.com";

    @Autowired
    private MockMvc mockMvc;

    // Begge services er mocks, så der skal ingen database til.
    @MockitoBean
    private CheckoutService checkoutService;

    @MockitoBean
    private PurchaseService purchaseService;

    @BeforeEach
    void setUp() {
        when(checkoutService.getVideoSummary(1L))
                .thenReturn(new CheckoutSummary("Video", "Klimadebat", "Folkemødet 2026", new BigDecimal("49.00")));
        when(checkoutService.getYearPassSummary(2L))
                .thenReturn(new CheckoutSummary("Årspas", "Årspas 2026", "Adgang til alle videoer fra Folkemødet 2026",
                        new BigDecimal("299.00")));
    }

    private static RequestPostProcessor customer() {
        return user(EMAIL).roles("USER");
    }

    // --- Login kræves ---

    @Test
    void guest_isRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/checkout/video/1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        verifyNoInteractions(purchaseService);
    }

    // --- Siden ---

    @Test
    void confirmPage_showsSummaryAndWaiverCheckbox() throws Exception {
        mockMvc.perform(get("/checkout/video/1").with(customer()))
                .andExpect(status().isOk())
                .andExpect(view().name("checkout/confirm"))
                .andExpect(content().string(containsString("Klimadebat")))
                .andExpect(content().string(containsString("49,00 kr.")))
                .andExpect(content().string(containsString("fortrydelsesret")))
                .andExpect(content().string(containsString("name=\"acceptWithdrawalWaiver\"")));
    }

    @Test
    void confirmPage_whenAlreadyOwned_hidesTheForm() throws Exception {
        when(purchaseService.hasAccessToVideo(EMAIL, 1L)).thenReturn(true);

        mockMvc.perform(get("/checkout/video/1").with(customer()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Du har allerede adgang")))
                .andExpect(content().string(not(containsString("Bekræft og betal"))));
    }

    // --- Kernen i #12: ingen betaling uden accept ---

    @Test
    void buyVideo_withoutCheckbox_isRejectedAndNothingIsBought() throws Exception {
        mockMvc.perform(post("/checkout/video/1").with(customer()).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("checkout/confirm"))
                .andExpect(model().attributeHasFieldErrors("form", "acceptWithdrawalWaiver"));

        verify(purchaseService, never()).buyVideo(any(), any());
    }

    @Test
    void buyYearPass_withCheckboxFalse_isRejectedAndNothingIsBought() throws Exception {
        mockMvc.perform(post("/checkout/year-pass/2").with(customer()).with(csrf())
                        .param("acceptWithdrawalWaiver", "false"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "acceptWithdrawalWaiver"));

        verify(purchaseService, never()).buyYearPass(any(), any());
    }

    /**
     * A started purchase, as PurchaseService returns it: only the payment reference is used here.
     */
    private static Purchase startedPurchase(String paymentReference) {
        Purchase purchase = mock(Purchase.class);
        when(purchase.getPaymentReference()).thenReturn(paymentReference);
        return purchase;
    }

    @Test
    void buyVideo_withCheckbox_startsPurchaseAndGoesToPayment() throws Exception {
        Purchase started = startedPurchase("fakePayment_video");
        when(purchaseService.buyVideo(EMAIL, 1L)).thenReturn(started);

        mockMvc.perform(post("/checkout/video/1").with(customer()).with(csrf())
                        .param("acceptWithdrawalWaiver", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/test-payment/fakePayment_video"));

        verify(purchaseService).buyVideo(EMAIL, 1L);
    }

    @Test
    void buyYearPass_withCheckbox_startsPurchaseAndGoesToPayment() throws Exception {
        Purchase started = startedPurchase("fakePayment_pass");
        when(purchaseService.buyYearPass(EMAIL, 2L)).thenReturn(started);

        mockMvc.perform(post("/checkout/year-pass/2").with(customer()).with(csrf())
                        .param("acceptWithdrawalWaiver", "true"))
                .andExpect(redirectedUrl("/test-payment/fakePayment_pass"));

        verify(purchaseService).buyYearPass(EMAIL, 2L);
    }

    // --- Øvrige tilfælde ---

    @Test
    void buy_whenAlreadyOwned_showsMessageInsteadOfError() throws Exception {
        when(purchaseService.buyYearPass(EMAIL, 2L)).thenThrow(new AlreadyPurchasedException("har allerede"));

        mockMvc.perform(post("/checkout/year-pass/2").with(customer()).with(csrf())
                        .param("acceptWithdrawalWaiver", "true"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Du har allerede adgang")));
    }

    @Test
    void unknownVideo_gives404() throws Exception {
        when(checkoutService.getVideoSummary(99L)).thenThrow(new NotFoundException("nope"));

        mockMvc.perform(get("/checkout/video/99").with(customer()))
                .andExpect(status().isNotFound())
                .andExpect(view().name("checkout/not-found"));
    }

    @Test
    void post_withoutCsrf_isRejected() throws Exception {
        mockMvc.perform(post("/checkout/video/1").with(customer())
                        .param("acceptWithdrawalWaiver", "true"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(purchaseService);
    }

}
