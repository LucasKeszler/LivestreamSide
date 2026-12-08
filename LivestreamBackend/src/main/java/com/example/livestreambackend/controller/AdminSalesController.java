package com.example.livestreambackend.controller;

import com.example.livestreambackend.service.SalesService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Admin: the sales overview (user story #19).
 *
 * @PreAuthorize applies to every method in the class, so only ADMIN has access. See MethodSecurityConfig.
 */
@Controller
@RequestMapping("/admin/sales")
@PreAuthorize("hasRole('ADMIN')")
public class AdminSalesController {

    private final SalesService salesService;

    public AdminSalesController(SalesService salesService) {
        this.salesService = salesService;
    }

    @GetMapping
    public String showSales(Model model) {
        model.addAttribute("sales", salesService.getSalesOverview());
        return "admin/sales";
    }
}
