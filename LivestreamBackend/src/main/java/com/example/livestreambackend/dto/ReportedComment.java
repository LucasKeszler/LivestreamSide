package com.example.livestreambackend.dto;

import java.util.List;

/**
 * A reported comment on the admin page "Rapporteringer": the comment, where it is and why it was reported.
 */
public class ReportedComment {

    private final Long commentId;
    private final Long videoId;
    private final String videoTitle;
    private final String authorName;
    private final String authorEmail;
    private final String text;
    private final boolean reply;
    private final String writtenLabel;
    private final int reportCount;
    /**
     * The reasons with counts, most common first, e.g. "Spam eller reklame (2)".
     */
    private final List<String> reasons;
    private final String lastReportedLabel;

    public ReportedComment(Long commentId, Long videoId, String videoTitle, String authorName, String authorEmail,
                           String text, boolean reply, String writtenLabel, int reportCount, List<String> reasons,
                           String lastReportedLabel) {
        this.commentId = commentId;
        this.videoId = videoId;
        this.videoTitle = videoTitle;
        this.authorName = authorName;
        this.authorEmail = authorEmail;
        this.text = text;
        this.reply = reply;
        this.writtenLabel = writtenLabel;
        this.reportCount = reportCount;
        this.reasons = List.copyOf(reasons);
        this.lastReportedLabel = lastReportedLabel;
    }

    public Long getCommentId() {
        return commentId;
    }

    public Long getVideoId() {
        return videoId;
    }

    public String getVideoTitle() {
        return videoTitle;
    }

    public String getAuthorName() {
        return authorName;
    }

    public String getAuthorEmail() {
        return authorEmail;
    }

    public String getText() {
        return text;
    }

    public boolean isReply() {
        return reply;
    }

    public String getWrittenLabel() {
        return writtenLabel;
    }

    public int getReportCount() {
        return reportCount;
    }

    public List<String> getReasons() {
        return reasons;
    }

    public String getLastReportedLabel() {
        return lastReportedLabel;
    }
}
