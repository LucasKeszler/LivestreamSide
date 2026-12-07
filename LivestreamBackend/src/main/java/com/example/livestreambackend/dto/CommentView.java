package com.example.livestreambackend.dto;

import java.util.List;

/**
 * One comment as shown under the video: author, time and text, likes, replies and what the viewer may do with it.
 */
public class CommentView {

    private final Long id;
    /**
     * The speaker's name for a verified speaker, otherwise the account's name.
     */
    private final String authorName;
    private final boolean verifiedSpeaker;
    /**
     * True if the author is one of the speakers in this video (shown as "Taler i videoen", like YouTube's creator label).
     */
    private final boolean speakerInVideo;
    private final String text;
    private final String timeAgoLabel;
    private final boolean deletable;
    private final int likeCount;
    private final boolean likedByViewer;
    /**
     * True if the viewer may report the comment (not the viewer's own comment).
     */
    private final boolean reportable;
    /**
     * True if the viewer has already reported the comment.
     */
    private final boolean reportedByViewer;
    /**
     * The replies, oldest first (like YouTube). Always empty for a reply (replies are one level deep).
     */
    private final List<CommentView> replies;

    public CommentView(Long id, String authorName, boolean verifiedSpeaker, boolean speakerInVideo, String text,
                       String timeAgoLabel, boolean deletable, int likeCount, boolean likedByViewer,
                       boolean reportable, boolean reportedByViewer, List<CommentView> replies) {
        this.id = id;
        this.authorName = authorName == null || authorName.isBlank() ? "Bruger" : authorName;
        this.verifiedSpeaker = verifiedSpeaker;
        this.speakerInVideo = speakerInVideo;
        this.text = text;
        this.timeAgoLabel = timeAgoLabel;
        this.deletable = deletable;
        this.likeCount = likeCount;
        this.likedByViewer = likedByViewer;
        this.reportable = reportable;
        this.reportedByViewer = reportedByViewer;
        this.replies = List.copyOf(replies);
    }

    public Long getId() {
        return id;
    }

    public String getAuthorName() {
        return authorName;
    }

    /**
     * The first letter of the name in upper case, for the round avatar.
     */
    public String getAuthorInitial() {
        return authorName.substring(0, 1).toUpperCase();
    }

    public boolean isVerifiedSpeaker() {
        return verifiedSpeaker;
    }

    public boolean isSpeakerInVideo() {
        return speakerInVideo;
    }

    public String getText() {
        return text;
    }

    public String getTimeAgoLabel() {
        return timeAgoLabel;
    }

    public boolean isDeletable() {
        return deletable;
    }

    public int getLikeCount() {
        return likeCount;
    }

    public boolean isLikedByViewer() {
        return likedByViewer;
    }

    public boolean isReportable() {
        return reportable;
    }

    public boolean isReportedByViewer() {
        return reportedByViewer;
    }

    public List<CommentView> getReplies() {
        return replies;
    }

    /**
     * "1 svar", "3 svar".
     */
    public String getReplyCountLabel() {
        return replies.size() + " svar";
    }
}
