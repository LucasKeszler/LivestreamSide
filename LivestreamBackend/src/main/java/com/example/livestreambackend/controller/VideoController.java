package com.example.livestreambackend.controller;

import com.example.livestreambackend.service.VideoCatalogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * The details page for one video (user story #4).
 * Open to guests (see "/videos/*" in SecurityConfig). An unknown id gives 404 via NotFoundException.
 * User story #13 extends this page with the player for customers who have bought the video.
 */
@Controller
public class VideoController {

    private final VideoCatalogService videoCatalogService;

    public VideoController(VideoCatalogService videoCatalogService) {
        this.videoCatalogService = videoCatalogService;
    }

    @GetMapping("/videos/{videoId}")
    public String videoDetails(@PathVariable Long videoId, Model model) {
        model.addAttribute("video", videoCatalogService.getVideoDetails(videoId));
        return "video";
    }
}
