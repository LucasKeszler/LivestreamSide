package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.AdminSpeakerRow;
import com.example.livestreambackend.dto.SpeakerForm;
import com.example.livestreambackend.dto.SpeakerOption;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.exception.SpeakerAlreadyExistsException;
import com.example.livestreambackend.model.Speaker;

import java.util.List;

/**
 * Speaker profiles in admin. A profile is created first; afterwards it can be chosen when a video is added.
 * Controllers depend only on this interface.
 */
public interface SpeakerService {

    /**
     * Creates a speaker profile from the admin form. Blank optional fields are stored as null.
     *
     * @throws SpeakerAlreadyExistsException if another speaker has the same name (ignoring case)
     */
    Speaker createSpeaker(SpeakerForm form);

    /**
     * All speakers for the admin list, sorted by name, each with their number of videos (also hidden ones).
     */
    List<AdminSpeakerRow> findAllForAdmin();

    /**
     * All speakers for the search field in the video form, sorted by name.
     */
    List<SpeakerOption> findAllOptions();

    /**
     * The speaker's current values as a filled-in form, for the edit page.
     *
     * @throws NotFoundException if the speaker does not exist
     */
    SpeakerForm getEditForm(Long speakerId);

    /**
     * Corrects a speaker profile. The change is shown on every video the speaker is in.
     *
     * @throws NotFoundException             if the speaker does not exist
     * @throws SpeakerAlreadyExistsException if another speaker has the new name (ignoring case)
     */
    void updateSpeaker(Long speakerId, SpeakerForm form);

    /**
     * The e-mail of the account linked to the speaker profile (the speaker's own account), or null.
     *
     * @throws NotFoundException if the speaker does not exist
     */
    String getLinkedAccountEmail(Long speakerId);
}
