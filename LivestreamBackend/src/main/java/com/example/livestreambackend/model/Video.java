package com.example.livestreambackend.model;

import jakarta.persistence.*;
import org.hibernate.annotations.ColumnDefault;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Entity
public class Video {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(length = 2000)
    private String description;

    private Integer durationMinutes;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(unique = true)
    private String videoReference;

    private String thumbnailUrl;

    /**
     * Hidden videos are not shown in the catalogue or search and cannot be bought (user story #18),
     * but customers who already have access can still watch them.
     * The column default makes Hibernate's ddl-auto=update fill existing rows with false.
     */
    @Column(nullable = false)
    @ColumnDefault("false")
    private boolean hidden;

    /**
     * When the video file was put online (the reference was attached), shown as e.g. "for 3 uger siden".
     * null while the video is "kommer snart".
     */
    private LocalDateTime publishedAt;

    /**
     * How many times the player has been opened by someone with access.
     * The column default makes Hibernate's ddl-auto=update fill existing rows with 0.
     */
    @Column(nullable = false)
    @ColumnDefault("0")
    private long viewCount;

    @ManyToOne(optional = false)
    @JoinColumn(name = "event_id")
    private Event event;

    @ManyToMany
    @JoinTable(
            name = "video_speaker",
            joinColumns = @JoinColumn(name = "video_id"),
            inverseJoinColumns = @JoinColumn(name = "speaker_id")
    )
    private Set<Speaker> speakers = new HashSet<>();

    protected Video() {
    }

    public Video(String title, String description, Integer durationMinutes, BigDecimal price, String thumbnailUrl, Event event, String videoReference) {
        this.title = title;
        this.description = description;
        this.durationMinutes = durationMinutes;
        this.price = price;
        this.thumbnailUrl = thumbnailUrl;
        this.event = event;
        this.videoReference = videoReference;
        if (videoReference != null) {
            this.publishedAt = LocalDateTime.now();
        }
    }

    /**
     * Attaches the file at the video service. The first time, the video counts as put online now;
     * replacing the file later does not change the upload time.
     */
    public void attachVideo(String videoReference) {
        this.videoReference = videoReference;
        if (videoReference != null && publishedAt == null) {
            this.publishedAt = LocalDateTime.now();
        }
    }

    /**
     * Counts one view; called when someone with access opens the player.
     */
    public void registerView() {
        viewCount++;
    }

    /**
     * Corrects the video's details (user story #18). The event cannot be changed here,
     * because that would move the video to another year pass.
     * A new price only applies to new purchases; existing purchases keep their copied amount.
     */
    public void editDetails(String title, String description, Integer durationMinutes,
                            BigDecimal price, String thumbnailUrl) {
        this.title = title;
        this.description = description;
        this.durationMinutes = durationMinutes;
        this.price = price;
        this.thumbnailUrl = thumbnailUrl;
    }

    /**
     * Replaces all speakers with the given ones.
     */
    public void replaceSpeakers(Collection<Speaker> newSpeakers) {
        speakers.clear();
        speakers.addAll(newSpeakers);
    }

    /**
     * Removes the video from the catalogue and search. Customers with access can still watch it.
     */
    public void hide() {
        this.hidden = true;
    }

    /**
     * Shows a hidden video in the catalogue and search again.
     */
    public void show() {
        this.hidden = false;
    }

    public boolean isHidden() {
        return hidden;
    }

    public boolean isAvailable() {
        return videoReference != null;
    }

    public void addSpeaker(Speaker speaker) {
        speakers.add(speaker);
    }

    public void removeSpeaker(Speaker speaker) {
        speakers.remove(speaker);
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    public Event getEvent() {
        return event;
    }

    public Set<Speaker> getSpeakers() {
        return Collections.unmodifiableSet(speakers);
    }

    public String getVideoReference() {
        return videoReference;
    }

    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }

    public long getViewCount() {
        return viewCount;
    }
}