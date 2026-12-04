package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.VideoDetails;
import com.example.livestreambackend.dto.YearVideoGroup;
import com.example.livestreambackend.exception.NotFoundException;

import java.util.List;

/**
 * Videokataloget på forsiden: alle videoer grupperet pr. år (ét event pr. år).
 * Also provides the details page for a single video.
 */
public interface VideoCatalogService {

    /**
     * Alle events med deres videoer, nyeste år først.
     * Inden for hvert år er videoerne sorteret efter titel.
     * Et event uden videoer er med i listen med en tom videoliste,
     * så et nyoprettet år kan vises, før videoerne er lagt op.
     *
     * @return én gruppe pr. event; tom liste, hvis der ingen events er
     */
    List<YearVideoGroup> getVideosGroupedByYear();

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
