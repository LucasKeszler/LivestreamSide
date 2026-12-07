package com.example.livestreambackend.controller;

import com.example.livestreambackend.dto.CommentForm;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.model.ReportReason;
import com.example.livestreambackend.service.CommentService;
import com.example.livestreambackend.service.VideoPlaybackService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.security.Principal;

/**
 * Comments under a video (on the playback page): writing, replying, deleting, liking and reporting.
 * <p>
 * Requires login (not in permitAll). The e-mail always comes from the logged-in user.
 * Who may do what is checked in {@link CommentService}. After each action the user comes back to the comment
 * (#comment-{id}) on the playback page.
 */
@Controller
public class VideoCommentController {

    private final CommentService commentService;
    private final VideoPlaybackService videoPlaybackService;

    public VideoCommentController(CommentService commentService, VideoPlaybackService videoPlaybackService) {
        this.commentService = commentService;
        this.videoPlaybackService = videoPlaybackService;
    }

    /**
     * A new comment, or a reply when the form has a parentId.
     */
    @PostMapping("/videos/{videoId}/comments")
    public String addComment(@PathVariable Long videoId, @Valid @ModelAttribute("commentForm") CommentForm form,
                             BindingResult bindingResult, Principal principal, Model model) {
        if (!bindingResult.hasErrors()) {
            try {
                Long commentId = commentService.addComment(principal.getName(), videoId, form.getParentId(), form.getText());
                return "redirect:/videos/" + videoId + "/watch#comment-" + commentId;
            } catch (IllegalArgumentException e) {
                bindingResult.rejectValue("text", "comment.invalid", e.getMessage());
            }
        }
        // Show the page again with the error under the field that was used (the text is kept).
        // The page has a form per comment, so the error is given as text and shown at the form with the same parentId.
        model.addAttribute("commentError", bindingResult.getFieldError("text").getDefaultMessage());
        model.addAttribute("playback", videoPlaybackService.getPlayback(principal.getName(), videoId));
        model.addAttribute("comments", commentService.getComments(principal.getName(), videoId));
        return "video-playback";
    }

    @PostMapping("/videos/{videoId}/comments/{commentId}/delete")
    public String deleteComment(@PathVariable Long videoId, @PathVariable Long commentId, Principal principal) {
        Long commentVideoId = commentService.deleteComment(principal.getName(), commentId);
        return "redirect:/videos/" + commentVideoId + "/watch#comments";
    }

    @PostMapping("/videos/{videoId}/comments/{commentId}/like")
    public String like(@PathVariable Long videoId, @PathVariable Long commentId, Principal principal) {
        Long commentVideoId = commentService.toggleLike(principal.getName(), commentId);
        return "redirect:/videos/" + commentVideoId + "/watch#comment-" + commentId;
    }

    @PostMapping("/videos/{videoId}/comments/{commentId}/report")
    public String report(@PathVariable Long videoId, @PathVariable Long commentId,
                         @RequestParam(required = false) ReportReason reason, Principal principal) {
        if (reason == null) {
            return "redirect:/videos/" + videoId + "/watch?reportMissingReason#comment-" + commentId;
        }
        try {
            Long commentVideoId = commentService.reportComment(principal.getName(), commentId, reason);
            return "redirect:/videos/" + commentVideoId + "/watch?reported#comment-" + commentId;
        } catch (IllegalArgumentException e) {
            // Own comment: there is no report button, so this only happens with a hand-made request
            return "redirect:/videos/" + videoId + "/watch#comment-" + commentId;
        }
    }

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String notFound() {
        return "video-not-found";
    }
}
