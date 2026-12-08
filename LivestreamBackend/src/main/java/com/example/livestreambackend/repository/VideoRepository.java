package com.example.livestreambackend.repository;

import com.example.livestreambackend.model.Event;
import com.example.livestreambackend.model.Video;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VideoRepository extends JpaRepository<Video, Long> {

    List<Video> findByEventIdOrderByTitleAsc(Long eventId);

    /**
     * All videos with their event and speakers loaded in the same query.
     * Without the EntityGraph, the speakers would be loaded lazily, one extra query per video,
     * and reading them outside a transaction would fail (open-in-view is off).
     */
    @EntityGraph(attributePaths = {"event", "speakers"})
    List<Video> findAllBy();

    /**
     * One video with its event and speakers, for the admin edit page.
     */
    @EntityGraph(attributePaths = {"event", "speakers"})
    Optional<Video> findWithEventAndSpeakersById(Long id);

    /**
     * The visible videos of one event, for the front page (one year at a time). Speakers loaded in the same query.
     */
    @EntityGraph(attributePaths = {"event", "speakers"})
    List<Video> findByEventAndHiddenFalse(Event event);

    /**
     * Only the videos that are not hidden (user story #18), for the catalogue and search. Same EntityGraph as above.
     */
    @EntityGraph(attributePaths = {"event", "speakers"})
    List<Video> findAllByHiddenFalse();

    /**
     * Is this reference to the video service already used by another video? (videoReference is unique)
     */
    boolean existsByVideoReference(String videoReference);

    /**
     * Same as above, but ignores the video being edited, so it can keep its own reference.
     */
    boolean existsByVideoReferenceAndIdNot(String videoReference, Long id);

    /**
     * The visible videos a speaker is in, with event and speakers loaded, for "Mine foredrag".
     */
    @EntityGraph(attributePaths = {"event", "speakers"})
    List<Video> findDistinctBySpeakersIdAndHiddenFalse(Long speakerId);

    /**
     * Every video a speaker is in (also hidden ones), so the speaker can watch them for free.
     */
    List<Video> findDistinctBySpeakersId(Long speakerId);
}
