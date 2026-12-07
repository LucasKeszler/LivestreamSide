package com.example.livestreambackend.dto;

import com.example.livestreambackend.model.Comment;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * The comment field under a video.
 */
public class CommentForm {

    @NotBlank(message = "Skriv en kommentar")
    @Size(max = Comment.MAX_LENGTH, message = "Kommentaren må højst være 1000 tegn")
    private String text;

    /**
     * The comment this is a reply to; null for a new top-level comment.
     */
    private Long parentId;

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }
}
