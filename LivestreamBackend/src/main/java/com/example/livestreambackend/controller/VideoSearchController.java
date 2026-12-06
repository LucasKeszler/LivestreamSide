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
 * While the user types, search.js asks for {@code /search?q=...&partial} and gets only the result list
 * back (the "results" fragment of search.html), so the results update without reloading the page.
 * Without JavaScript the normal form still works.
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

    /** Only the result list, for live search while typing. Same search, same template, no page around it. */
    @GetMapping(value = "/search", params = "partial")
    public String searchResults(@RequestParam(name = "q", required = false) String query,
                                @RequestParam(required = false) Integer year,
                                Principal principal,
                                Model model) {
        model.addAttribute("results", videoSearchService.search(query, year));
        model.addAttribute("access", accessFor(principal));
        return "search :: results";
    }

    /** Decides which results get a lock – same rule as the front page. principal is null for guests. */
    private VideoAccess accessFor(Principal principal) {
        return purchaseService.getVideoAccess(principal == null ? null : principal.getName());
    }
}
