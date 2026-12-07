package com.example.livestreambackend.controller;

import com.example.livestreambackend.dto.VideoDetails;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.service.PurchaseService;
import com.example.livestreambackend.service.VideoCatalogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.security.Principal;

/**
 * The details page for one video (user story #4).
 * Open to guests (see "/videos/*" in SecurityConfig). An unknown id gives 404 via NotFoundException.
 * Watching happens on a separate page, /videos/{id}/watch (user story #13), which requires login.
 */
@Controller
public class VideoController {

    private final VideoCatalogService videoCatalogService;
    private final PurchaseService purchaseService;

    public VideoController(VideoCatalogService videoCatalogService, PurchaseService purchaseService) {
        this.videoCatalogService = videoCatalogService;
        this.purchaseService = purchaseService;
    }

    /**
     * principal is null for guests, who never have access.
     */
    @GetMapping("/videos/{videoId}")
    public String videoDetails(@PathVariable Long videoId, Principal principal, Model model) {
        VideoDetails video = videoCatalogService.getVideoDetails(videoId);
        // Already bought (or admin): show "Se video" instead of the buy box
        boolean hasAccess = principal != null && purchaseService.hasAccessToVideo(principal.getName(), videoId);
        // A hidden video (user story #18) only exists for those who can still watch it
        if (!video.isVisibleTo(hasAccess)) {
            throw new NotFoundException("Video not found: " + videoId);
        }
        model.addAttribute("video", video);
        model.addAttribute("hasAccess", hasAccess);
        return "video";
    }
}
