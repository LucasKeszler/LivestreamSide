package com.example.livestreambackend.controller;

import com.example.livestreambackend.config.SecurityConfig;
import com.example.livestreambackend.model.*;
import com.example.livestreambackend.service.PurchaseService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Where the customer lands after the (fake) payment. The service is a mock.
 */
@WebMvcTest(TestPaymentController.class)
@Import(SecurityConfig.class)
class TestPaymentControllerTest {

    private static final String REF = "fakePayment_123";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PurchaseService purchaseService;

    private final Account customer = new Account("kunde@example.com", "Kunde", "hash", Role.USER);
    private final Event event = new Event("Folkemødet 2026", new BigDecimal("299.00"), "Allinge", 2026);

    @Test
    void payingForAVideo_goesStraightToThePlayer() throws Exception {
        Video video = new Video("Klimadebat", null, 45, new BigDecimal("49.00"), null, event, "ref-1");
        ReflectionTestUtils.setField(video, "id", 7L);
        when(purchaseService.confirmPurchase(REF)).thenReturn(Purchase.ofVideo(customer, video));

        mockMvc.perform(post("/test-payment/" + REF + "/pay").with(user("kunde@example.com")).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/videos/7/watch?paid"));

        // Ownership is checked before the purchase is confirmed
        var inOrder = inOrder(purchaseService);
        inOrder.verify(purchaseService).getPendingPurchase("kunde@example.com", REF);
        inOrder.verify(purchaseService).confirmPurchase(REF);
    }

    @Test
    void payingForAYearPass_goesToMyPurchases() throws Exception {
        when(purchaseService.confirmPurchase(REF)).thenReturn(Purchase.ofYearPass(customer, event));

        mockMvc.perform(post("/test-payment/" + REF + "/pay").with(user("kunde@example.com")).with(csrf()))
                .andExpect(redirectedUrl("/my-purchases?paid"));
    }

    @Test
    void cancelling_goesBackToTheFrontPage() throws Exception {
        mockMvc.perform(post("/test-payment/" + REF + "/cancel").with(user("kunde@example.com")).with(csrf()))
                .andExpect(redirectedUrl("/?cancelled"));

        verify(purchaseService).cancelPurchase(REF);
    }
}
