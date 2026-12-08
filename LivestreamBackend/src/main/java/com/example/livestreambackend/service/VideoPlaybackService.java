package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.VideoPlayback;
import com.example.livestreambackend.exception.NotFoundException;

/**
 * The contract for playing purchased videos (user story #13).
 */
public interface VideoPlaybackService {

    /**
     * What the playback page may show the account for this video.
     * <p>
     * A signed, time-limited playback URL is only created when the account has a PAID purchase
     * of the video or a PAID year pass for its event, and the video has been uploaded.
     * The result also tells whether access comes from a single purchase or a year pass.
     *
     * @param email the logged-in user's email (Spring Security's username)
     * @throws NotFoundException if the account or the video does not exist
     */
    VideoPlayback getPlayback(String email, Long videoId);
}
