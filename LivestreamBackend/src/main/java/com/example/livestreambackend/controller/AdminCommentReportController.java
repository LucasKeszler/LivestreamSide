package com.example.livestreambackend.controller;

import com.example.livestreambackend.service.CommentService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Admin: reported comments ("Rapporteringer"). The admin deletes the comment or dismisses the reports.
 */
@Controller
@RequestMapping("/admin/comment-reports")
@PreAuthorize("hasRole('ADMIN')")
public class AdminCommentReportController {

    private final CommentService commentService;

    public AdminCommentReportController(CommentService commentService) {
        this.commentService = commentService;
    }

    @GetMapping
    public String showReports(Model model) {
        model.addAttribute("reports", commentService.getReportedComments());
        return "admin/comment-reports";
    }

    @PostMapping("/{commentId}/delete")
    public String deleteComment(@PathVariable Long commentId) {
        commentService.deleteReportedComment(commentId);
        return "redirect:/admin/comment-reports?deleted";
    }

    @PostMapping("/{commentId}/dismiss")
    public String dismiss(@PathVariable Long commentId) {
        commentService.dismissReports(commentId);
        return "redirect:/admin/comment-reports?dismissed";
    }
}
