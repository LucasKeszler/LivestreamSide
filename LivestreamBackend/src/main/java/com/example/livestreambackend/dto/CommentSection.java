package com.example.livestreambackend.dto;

import com.example.livestreambackend.model.ReportReason;

import java.util.List;

/**
 * The comments under a video on the playback page. Only users with access to the video see and write comments.
 */
public class CommentSection {

    private final Long videoId;
    private final boolean canComment;
    private final List<CommentView> comments;

    public CommentSection(Long videoId, boolean canComment, List<CommentView> comments) {
        this.videoId = videoId;
        this.canComment = canComment;
        this.comments = List.copyOf(comments);
    }

    /**
     * For a user without access: no comments and no comment field.
     */
    public static CommentSection locked(Long videoId) {
        return new CommentSection(videoId, false, List.of());
    }

    public Long getVideoId() {
        return videoId;
    }

    public boolean isCanComment() {
        return canComment;
    }

    public List<CommentView> getComments() {
        return comments;
    }

    /**
     * All comments including replies, like YouTube's count.
     */
    public int getCount() {
        return comments.size() + comments.stream().mapToInt(comment -> comment.getReplies().size()).sum();
    }

    /**
     * The choices in "Rapportér kommentar".
     */
    public List<ReportReason> getReportReasons() {
        return List.of(ReportReason.values());
    }

    /**
     * "Kommentarer" (no comments yet), "1 kommentar", "12 kommentarer".
     */
    public String getCountLabel() {
        int count = getCount();
        return switch (count) {
            case 0 -> "Kommentarer";
            case 1 -> "1 kommentar";
            default -> count + " kommentarer";
        };
    }
}
