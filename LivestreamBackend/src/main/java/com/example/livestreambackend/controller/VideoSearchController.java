package com.example.livestreambackend.controller;

import com.example.livestreambackend.dto.VideoAccess;
import com.example.livestreambackend.dto.VideoSearchResult;
import com.example.livestreambackend.service.PurchaseService;
import com.example.livestreambackend.service.VideoSearchService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.List;

/**
 * Search page for guests: search in title and speaker, filter on year (user story #5).
 * Uses GET with query parameters, e.g. /search?q=klima&year=2026,
 * so a search can be bookmarked or shared as a link.
 * <p>
 * The search field is in the header on every page. While the user types, header-search.js asks for
 * {@code /search?suggest&q=...} and shows the suggestions under the field (fragments/search-suggestions.html).
 * Enter opens this page with all results. Without JavaScript the header form still works.
 */
@Controller
public class VideoSearchController {

    private final VideoSearchService videoSearchService;
    private final PurchaseService purchaseService;

    public VideoSearchController(VideoSearchService videoSearchService, PurchaseService purchaseService) {
        this.videoSearchService = videoSearchService;
        this.purchaseService = purchaseService;
    }

    @GetMapping("/search")
    public String search(@RequestParam(name = "q", required = false) String query,
                         @RequestParam(required = false) Integer year,
                         Principal principal,
                         Model model) {
        List<VideoSearchResult> results = videoSearchService.search(query, year);

        model.addAttribute("results", results);
        model.addAttribute("access", accessFor(principal));
        model.addAttribute("years", videoSearchService.getAvailableYears());
        // Sent back so the form keeps what the user typed and chose.
        model.addAttribute("q", query);
        model.addAttribute("year", year);
        return "search";
    }

    /**
     * Suggestions under the header search field while typing: matching speakers and videos, only the list.
     */
    @GetMapping(value = "/search", params = "suggest")
    public String suggestions(@RequestParam(name = "q", required = false) String query,
                              Principal principal,
                              Model model) {
        model.addAttribute("speakers", videoSearchService.searchSpeakers(query));
        model.addAttribute("results", videoSearchService.search(query, null));
        model.addAttribute("access", accessFor(principal));
        return "fragments/search-suggestions :: suggestions";
    }

    /**
     * Decides which results get a lock – same rule as the front page. principal is null for guests.
     */
    private VideoAccess accessFor(Principal principal) {
        return purchaseService.getVideoAccess(principal == null ? null : principal.getName());
    }
}
