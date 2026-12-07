package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.CommentSection;
import com.example.livestreambackend.dto.ReportedComment;
import com.example.livestreambackend.model.ReportReason;

import java.util.List;

/**
 * Comments under a video, like on YouTube: comments, replies, likes and reports.
 * <p>
 * Everything a user does requires access to the video (the same rule as the player, {@link PurchaseService#hasAccessToVideo}).
 */
public interface CommentService {

    /**
     * The comments under the video, newest first, each with its replies (oldest first). A user without access
     * to the video gets {@link CommentSection#locked(Long)} (no comments and no comment field).
     *
     * @throws com.example.livestreambackend.exception.NotFoundException if the video does not exist
     */
    CommentSection getComments(String email, Long videoId);

    /**
     * Adds a comment, or a reply when parentId is set. The speakers in the video who have an account get a
     * notification, and so does the author of the comment that is replied to.
     *
     * @return the id of the new comment (for the link to it)
     * @throws com.example.livestreambackend.exception.NotFoundException if the video, or the comment replied to
     *                                                                    under the same video, does not exist
     * @throws org.springframework.security.access.AccessDeniedException without access to the video
     * @throws IllegalArgumentException                                  if the text is blank or too long
     */
    Long addComment(String email, Long videoId, Long parentId, String text);

    /**
     * Deletes a comment together with its replies, likes and reports. Only the author and admins may delete it.
     *
     * @return the id of the video the comment was under, for the redirect
     * @throws com.example.livestreambackend.exception.NotFoundException if the comment does not exist
     * @throws org.springframework.security.access.AccessDeniedException if the user is neither the author nor an admin
     */
    Long deleteComment(String email, Long commentId);

    /**
     * "Synes godt om": likes the comment, or removes the like if the user already likes it.
     *
     * @return the id of the video the comment is under
     * @throws com.example.livestreambackend.exception.NotFoundException if the comment does not exist
     * @throws org.springframework.security.access.AccessDeniedException without access to the video
     */
    Long toggleLike(String email, Long commentId);

    /**
     * "Rapportér kommentar". Reporting the same comment again does nothing.
     *
     * @return the id of the video the comment is under
     * @throws com.example.livestreambackend.exception.NotFoundException if the comment does not exist
     * @throws org.springframework.security.access.AccessDeniedException without access to the video
     * @throws IllegalArgumentException                                  if it is the user's own comment, or no reason is given
     */
    Long reportComment(String email, Long commentId, ReportReason reason);

    // ---------- Admin: "Rapporteringer" ----------

    /**
     * The reported comments, the most reported first.
     */
    List<ReportedComment> getReportedComments();

    /**
     * How many comments are reported, for the admin's red dot.
     */
    long countReportedComments();

    /**
     * The admin finds the comment fine: the reports are removed and the comment stays.
     */
    void dismissReports(Long commentId);

    /**
     * The admin deletes a reported comment (with its replies, likes and reports).
     *
     * @throws com.example.livestreambackend.exception.NotFoundException if the comment does not exist
     */
    void deleteReportedComment(Long commentId);
}
