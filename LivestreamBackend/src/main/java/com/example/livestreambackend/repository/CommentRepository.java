package com.example.livestreambackend.repository;

import com.example.livestreambackend.model.Comment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    /**
     * The comments under a video, newest first, with the author (and the author's speaker profile) loaded.
     */
    @EntityGraph(attributePaths = {"account", "account.speaker"})
    List<Comment> findByVideoIdOrderByCreatedAtDescIdDesc(Long videoId);

    /**
     * The replies to a comment, for deleting them together with it.
     */
    List<Comment> findByParentId(Long parentId);

    /**
     * One comment with its author and video, for deleting, replying, liking and reporting.
     */
    @EntityGraph(attributePaths = {"account", "account.speaker", "video", "parent"})
    Optional<Comment> findWithAccountAndVideoById(Long id);
}
