package com.example.livestreambackend.repository;

import com.example.livestreambackend.model.CommentLike;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CommentLikeRepository extends JpaRepository<CommentLike, Long> {

    /**
     * All likes on the comments under a video, for the counts and the viewer's own likes (one query).
     */
    List<CommentLike> findByCommentVideoId(Long videoId);

    Optional<CommentLike> findByCommentIdAndAccountId(Long commentId, Long accountId);

    /**
     * Removes the likes when the comments are deleted.
     */
    void deleteByCommentIdIn(Collection<Long> commentIds);
}
