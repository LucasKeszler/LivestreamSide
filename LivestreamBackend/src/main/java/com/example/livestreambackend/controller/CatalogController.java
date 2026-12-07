package com.example.livestreambackend.controller;

import com.example.livestreambackend.service.PurchaseService;
import com.example.livestreambackend.service.VideoCatalogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;

/**
 * Forsiden: videokataloget, ét år ad gangen (wireframe 1).
 * "/" er offentlig i SecurityConfig, så gæster kan se kataloget uden at logge ind.
 * Brugere sendes også hertil efter login.
 */
@Controller
public class CatalogController {

    private final VideoCatalogService videoCatalogService;
    private final PurchaseService purchaseService;

    public CatalogController(VideoCatalogService videoCatalogService, PurchaseService purchaseService) {
        this.videoCatalogService = videoCatalogService;
        this.purchaseService = purchaseService;
    }

    /**
     * Shows one year at a time: the newest by default, another with ?year=2024 (the year buttons).
     * ?all=true (the "Alle videoer" button) shows every year at once.
     * An unknown year gives 404 via NotFoundException. principal is null for guests, who have access to nothing.
     */
    @GetMapping("/")
    public String showCatalog(@RequestParam(required = false) Integer year,
                              @RequestParam(defaultValue = "false") boolean all,
                              Principal principal, Model model) {
        model.addAttribute("catalog", all ? videoCatalogService.getAllVideosPage() : videoCatalogService.getCatalogPage(year));
        // Decides which cards get a lock and link to the player
        model.addAttribute("access", purchaseService.getVideoAccess(principal == null ? null : principal.getName()));
        return "index";
    }
}
