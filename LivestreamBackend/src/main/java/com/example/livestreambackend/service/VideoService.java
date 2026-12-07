package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.AdminVideoRow;
import com.example.livestreambackend.dto.VideoForm;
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
     * The speakers are existing speaker profiles (created first under Admin – Talere).
     *
     * @param speakerIds     ids of the chosen speaker profiles; duplicates are only added once; at least one is required
     * @param videoReference the video's id at the video service, or null/blank if not uploaded yet
     * @throws NotFoundException                   if the event does not exist
     * @throws VideoReferenceAlreadyInUseException if another video already has the reference
     * @throws IllegalArgumentException            if no speaker is chosen, or a chosen speaker does not exist
     */
    Video createVideo(Long eventId, String title, String description, Integer durationMinutes,
                      BigDecimal price, String thumbnailUrl, List<Long> speakerIds, String videoReference);

    /**
     * All videos for the admin list, newest year first and then by title. Hidden videos are included.
     */
    List<AdminVideoRow> findAllForAdmin();

    /**
     * The video's current values as a filled-in form, for the edit page (user story #18).
     *
     * @throws NotFoundException if the video does not exist
     */
    VideoForm getEditForm(Long videoId);

    /**
     * The title and event of the video being edited, shown above the form.
     */
    AdminVideoRow getAdminRow(Long videoId);

    /**
     * Corrects a video (user story #18). The event cannot be changed; the event id in the form is ignored.
     * The speakers are replaced by the chosen speaker profiles.
     *
     * @throws NotFoundException                   if the video does not exist
     * @throws VideoReferenceAlreadyInUseException if another video already has the reference
     * @throws IllegalArgumentException            if no speaker is chosen, or a chosen speaker does not exist
     */
    void updateVideo(Long videoId, String title, String description, Integer durationMinutes,
                     BigDecimal price, String thumbnailUrl, List<Long> speakerIds, String videoReference);

    /**
     * Hides or shows a video (user story #18). Hidden videos are not shown in the catalogue or search
     * and cannot be bought, but customers with access can still watch them.
     *
     * @throws NotFoundException if the video does not exist
     */
    void setHidden(Long videoId, boolean hidden);
}
