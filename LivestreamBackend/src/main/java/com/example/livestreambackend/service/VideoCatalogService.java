package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.CatalogPage;
import com.example.livestreambackend.dto.VideoDetails;
import com.example.livestreambackend.exception.NotFoundException;

/**
 * Videokataloget på forsiden: videoerne fra ét år ad gangen (ét event pr. år).
 * Also provides the details page for a single video.
 */
public interface VideoCatalogService {

    /**
     * The front page: a button for every year, and the videos of one year.
     * Only the selected year's videos are loaded, so the page stays fast with many years of videos.
     * Within the year the videos are sorted by title; hidden videos (user story #18) are left out.
     * A year without videos is still shown (with an empty list), so a new event can be shown before videos are added.
     *
     * @param year the year to show, or null for the newest year
     * @return the page; {@link CatalogPage#empty()} if there are no events
     * @throws NotFoundException if there is no event in the given year
     */
    CatalogPage getCatalogPage(Integer year);

    /**
     * The "Alle videoer" button: every year at once, newest year first, with the same year buttons.
     * Within each year the videos are sorted by title like on {@link #getCatalogPage(Integer)}; hidden videos are left out.
     *
     * @return the page; {@link CatalogPage#empty()} if there are no events
     */
    CatalogPage getAllVideosPage();

    /**
     * Everything the details page shows about one video: title, description, duration, price,
     * which event it is from, its speakers, and whether the video file has been uploaded yet.
     * Anyone can see this, also guests; whether the customer may watch the video is checked separately.
     *
     * @param videoId the id of the video
     * @return the details of the video
     * @throws NotFoundException if no video has the given id
     */
    VideoDetails getVideoDetails(Long videoId);

}
