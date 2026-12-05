package com.example.livestreambackend.controller;

import com.example.livestreambackend.service.PurchaseService;
import com.example.livestreambackend.service.VideoCatalogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;

/**
 * Forsiden: videokataloget grupperet pr. år (wireframe 1).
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

    /** principal is null for guests, who have access to nothing. */
    @GetMapping("/")
    public String showCatalog(Principal principal, Model model) {
        model.addAttribute("groups", videoCatalogService.getVideosGroupedByYear());
        // Decides "Se video" or "Køb video" on each card
        model.addAttribute("access", purchaseService.getVideoAccess(principal == null ? null : principal.getName()));
        return "index";
    }
}
