package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.AdminVideoRow;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.exception.VideoReferenceAlreadyInUseException;
import com.example.livestreambackend.model.Video;

import java.math.BigDecimal;
import java.util.List;

/**
 * The contract for creating videos in admin (user story #17).
 * Controllers depend only on this interface.
 */
public interface VideoService {

    /**
     * Creates a video in an event, so it is shown in the catalogue.
     * Only the reference to the video service is stored, never the file itself.
     * If no reference is given yet, the video shows as "kommer snart" until it is attached.
     * Speakers are reused if a speaker with the same name (ignoring case) exists, otherwise created.
     *
     * @param speakerNames   speaker names; blanks are ignored and duplicates only added once; at least one is required
     * @param videoReference the video's id at the video service, or null/blank if not uploaded yet
     * @throws NotFoundException                   if the event does not exist
     * @throws VideoReferenceAlreadyInUseException if another video already has the reference
     * @throws IllegalArgumentException            if no speaker name is given
     */
    Video createVideo(Long eventId, String title, String description, Integer durationMinutes,
                      BigDecimal price, String thumbnailUrl, List<String> speakerNames, String videoReference);

    /** All videos for the admin list, newest year first and then by title. */
    List<AdminVideoRow> findAllForAdmin();
}
