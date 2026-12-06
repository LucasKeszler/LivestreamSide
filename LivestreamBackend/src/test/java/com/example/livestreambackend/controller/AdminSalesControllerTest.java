package com.example.livestreambackend.controller;

import com.example.livestreambackend.config.MethodSecurityConfig;
import com.example.livestreambackend.config.SecurityConfig;
import com.example.livestreambackend.dto.EventSales;
import com.example.livestreambackend.dto.SalesOverview;
import com.example.livestreambackend.service.SalesService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AdminSalesController.class)
@Import({SecurityConfig.class, MethodSecurityConfig.class})
class AdminSalesControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SalesService salesService;

    @Test
    void guest_isRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/admin/sales"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void normalUser_isForbidden() throws Exception {
        mockMvc.perform(get("/admin/sales").with(user("kunde@example.com").roles("USER")))
                .andExpect(status().isForbidden());

        verifyNoInteractions(salesService);
    }

    @Test
    void admin_seesSalesPerEventAndTotals() throws Exception {
        when(salesService.getSalesOverview()).thenReturn(new SalesOverview(List.of(
                new EventSales(2026, "Folkemødet 2026", 2, new BigDecimal("98.00"), 1, new BigDecimal("299.00")),
                new EventSales(2025, "Folkemødet 2025", 1, new BigDecimal("39.00"), 0, BigDecimal.ZERO))));

        mockMvc.perform(get("/admin/sales").with(user("admin@example.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/sales"))
                .andExpect(content().string(containsString("Folkemødet 2026")))
                .andExpect(content().string(containsString("98,00 kr.")))
                .andExpect(content().string(containsString("397,00 kr."))) // 2026 in total
                .andExpect(content().string(containsString("436,00 kr."))); // everything in total
    }
}
