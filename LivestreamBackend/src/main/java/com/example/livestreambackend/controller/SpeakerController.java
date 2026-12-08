package com.example.livestreambackend.controller;

import com.example.livestreambackend.service.PurchaseService;
import com.example.livestreambackend.service.SpeakerAccountService;
import com.example.livestreambackend.service.VideoSearchService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;

/**
 * The "Talere" page with all speakers, and a speaker's profile page: picture (or a default picture), name, title, bio and all the videos the speaker is in.
 * Every speaker name on the site links here. Public like the catalogue ("/speakers" and "/speakers/*" in permitAll);
 * the videos get a lock with the same rule as the front page.
 */
@Controller
public class SpeakerController {

    private final VideoSearchService videoSearchService;
    private final PurchaseService purchaseService;
    private final SpeakerAccountService speakerAccountService;

    public SpeakerController(VideoSearchService videoSearchService, PurchaseService purchaseService,
                             SpeakerAccountService speakerAccountService) {
        this.videoSearchService = videoSearchService;
        this.purchaseService = purchaseService;
        this.speakerAccountService = speakerAccountService;
    }

    /**
     * All speakers A–Z (the "Talere" link in the header). ?letter=A shows only names starting with A.
     * The letters are plain links, so the page works without JavaScript and a filter can be shared.
     */
    @GetMapping("/speakers")
    public String list(@RequestParam(required = false) String letter, Model model) {
        model.addAttribute("directory", videoSearchService.getSpeakerDirectory(letter));
        return "speakers";
    }

    /**
     * The small card shown when the mouse is over a speaker name (static/js/speaker-card.js).
     * Returns only the fragment, like the search suggestions (/search?suggest). Public, like the profile.
     */
    @GetMapping(value = "/speakers/{speakerId}", params = "card")
    public String card(@PathVariable Long speakerId, Model model) {
        model.addAttribute("speaker", videoSearchService.getSpeakerProfile(speakerId));
        return "fragments/speaker-hovercard :: card";
    }

    @GetMapping("/speakers/{speakerId}")
    public String profile(@PathVariable Long speakerId, Principal principal, Model model) {
        model.addAttribute("speaker", videoSearchService.getSpeakerProfile(speakerId));
        // principal is null for guests: they see every video locked
        String email = principal == null ? null : principal.getName();
        model.addAttribute("access", purchaseService.getVideoAccess(email));
        // "Er det dig? Gør krav på profilen" (user story C)
        model.addAttribute("claimState", speakerAccountService.getClaimState(email, speakerId));
        return "speaker";
    }
}
