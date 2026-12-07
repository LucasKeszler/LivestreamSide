package com.example.livestreambackend.repository;

import com.example.livestreambackend.model.CommentReport;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;

public interface CommentReportRepository extends JpaRepository<CommentReport, Long> {

    /**
     * The viewer's own reports on the comments under a video, so "Rapportér" can show "Rapporteret".
     */
    List<CommentReport> findByAccountIdAndCommentVideoId(Long accountId, Long videoId);

    boolean existsByCommentIdAndAccountId(Long commentId, Long accountId);

    /**
     * All reports with the comment, its author and video, for the admin page (oldest first).
     */
    @EntityGraph(attributePaths = {"comment", "comment.account", "comment.account.speaker", "comment.video"})
    List<CommentReport> findAllByOrderByCreatedAtAsc();

    /**
     * How many comments are reported (a comment reported by several users counts once), for the admin's red dot.
     */
    @Query("select count(distinct r.comment.id) from CommentReport r")
    long countReportedComments();

    /**
     * Removes the reports when the admin dismisses them or the comments are deleted.
     */
    void deleteByCommentIdIn(Collection<Long> commentIds);
}
