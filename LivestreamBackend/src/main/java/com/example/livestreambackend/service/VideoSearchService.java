package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.SpeakerDirectory;
import com.example.livestreambackend.dto.SpeakerProfile;
import com.example.livestreambackend.dto.SpeakerSuggestion;
import com.example.livestreambackend.dto.VideoSearchResult;

import java.util.List;

/**
 * Searching and filtering the video catalogue (user story #5).
 */
public interface VideoSearchService {

    /**
     * Finds videos whose title or one of whose speakers contains the search text,
     * optionally only from one year. Matching ignores upper/lower case.
     *
     * @param query search text; null or blank means "no text search"
     * @param year  only videos from this year; null means "all years"
     * @return matching videos, newest year first and then by title; empty list if nothing matches
     */
    List<VideoSearchResult> search(String query, Integer year);

    /**
     * Finds speakers whose name contains the search text, for the suggestions under the header search field.
     * Only speakers in at least one visible video are found. Matching ignores upper/lower case.
     *
     * @param query search text; null or blank gives an empty list
     * @return at most {@link #MAX_SPEAKER_SUGGESTIONS} speakers, sorted by name, each with their number of visible videos
     */
    List<SpeakerSuggestion> searchSpeakers(String query);

    /**
     * A speaker's profile page: the speaker's details and the visible videos they are in,
     * grouped by year (newest first) and sorted by title within a year. Hidden videos (user story #18) are left out.
     *
     * @throws com.example.livestreambackend.exception.NotFoundException if the speaker does not exist
     */
    SpeakerProfile getSpeakerProfile(Long speakerId);

    /**
     * The "Talere" page: speakers sorted by name in Danish order (Æ, Ø, Å after Z), optionally only those whose
     * name starts with one letter. Every speaker profile is included (also one without videos yet),
     * each with their number of visible videos.
     *
     * @param letter e.g. "A" (upper/lower case ignored), or "#" for names not starting with a letter;
     *               null or blank means all speakers
     */
    SpeakerDirectory getSpeakerDirectory(String letter);

    /**
     * How many speakers the suggestions show at most.
     */
    int MAX_SPEAKER_SUGGESTIONS = 5;

    /**
     * The years that have an event, newest first. Used for the year filter.
     */
    List<Integer> getAvailableYears();
}
