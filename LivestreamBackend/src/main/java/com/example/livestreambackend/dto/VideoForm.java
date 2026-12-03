package com.example.livestreambackend.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

/** Data from the "Tilføj video" form in admin (user story #17). */
public class VideoForm {

    @NotNull(message = "Vælg et event")
    private Long eventId;

    @NotBlank(message = "Titel skal udfyldes")
    @Size(max = 255, message = "Titlen må højst være 255 tegn")
    private String title;

    @Size(max = 2000, message = "Beskrivelsen må højst være 2000 tegn")
    private String description;

    @Min(value = 1, message = "Varigheden skal være mindst 1 minut")
    @Max(value = 1440, message = "Varigheden må højst være 1440 minutter")
    private Integer durationMinutes;

    @NotNull(message = "Pris skal udfyldes")
    @DecimalMin(value = "0.00", inclusive = false, message = "Prisen skal være større end 0")
    @Digits(integer = 8, fraction = 2, message = "Prisen må højst have 2 decimaler")
    private BigDecimal price;

    @Size(max = 255, message = "Thumbnail-linket må højst være 255 tegn")
    private String thumbnailUrl;

    /** Speaker names separated by commas, e.g. "Mette Hansen, Lars Jensen". At least one is required. */
    @NotBlank(message = "Angiv mindst én taler")
    @Pattern(regexp = ".*\\p{L}.*", message = "Angiv mindst én taler")
    @Size(max = 1000, message = "Talerfeltet må højst være 1000 tegn")
    private String speakerNames;

    /** The video's id at the video service (e.g. Bunny Stream or Mux). Optional until the file is uploaded. */
    @Size(max = 255, message = "Video-referencen må højst være 255 tegn")
    private String videoReference;

    /**
     * The speaker names from the text field as a list.
     * Only splits on commas; the service trims, removes blanks and duplicates.
     */
    public List<String> toSpeakerNameList() {
        if (speakerNames == null) {
            return List.of();
        }
        return Arrays.asList(speakerNames.split(","));
    }

    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl;
    }

    public String getSpeakerNames() {
        return speakerNames;
    }

    public void setSpeakerNames(String speakerNames) {
        this.speakerNames = speakerNames;
    }

    public String getVideoReference() {
        return videoReference;
    }

    public void setVideoReference(String videoReference) {
        this.videoReference = videoReference;
    }
}
