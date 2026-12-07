package com.example.livestreambackend.controller;

import com.example.livestreambackend.dto.CommentForm;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.service.CommentService;
import com.example.livestreambackend.service.VideoPlaybackService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.security.Principal;

/**
 * Playback page for a video (user story #13, wireframe 4).
 * <p>
 * The page requires login, because it is not listed in permitAll() in SecurityConfig.
 * The email always comes from the logged-in user, never from the URL.
 * Without access the page shows a locked player with links to the checkout pages.
 */
@Controller
public class VideoPlaybackController {

    private final VideoPlaybackService videoPlaybackService;
    private final CommentService commentService;

    public VideoPlaybackController(VideoPlaybackService videoPlaybackService, CommentService commentService) {
        this.videoPlaybackService = videoPlaybackService;
        this.commentService = commentService;
    }

    @GetMapping("/videos/{videoId}/watch")
    public String watch(@PathVariable Long videoId, Principal principal, Model model) {
        model.addAttribute("playback", videoPlaybackService.getPlayback(principal.getName(), videoId));
        // Comments under the video, like on YouTube (only for users with access)
        model.addAttribute("comments", commentService.getComments(principal.getName(), videoId));
        model.addAttribute("commentForm", new CommentForm());
        return "video-playback";
    }

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String notFound() {
        return "video-not-found";
    }
}
