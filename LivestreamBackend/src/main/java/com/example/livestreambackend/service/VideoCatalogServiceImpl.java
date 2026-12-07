package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.CatalogPage;
import com.example.livestreambackend.dto.CatalogVideo;
import com.example.livestreambackend.dto.SpeakerInfo;
import com.example.livestreambackend.dto.SpeakerRef;
import com.example.livestreambackend.dto.VideoDetails;
import com.example.livestreambackend.dto.YearVideoGroup;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.model.Event;
import com.example.livestreambackend.model.Speaker;
import com.example.livestreambackend.model.Video;
import com.example.livestreambackend.repository.EventRepository;
import com.example.livestreambackend.repository.VideoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;


@Service
public class VideoCatalogServiceImpl implements VideoCatalogService {

    private final VideoRepository videoRepository;
    private final EventRepository eventRepository;

    public VideoCatalogServiceImpl(VideoRepository videoRepository, EventRepository eventRepository) {
        this.videoRepository = videoRepository;
        this.eventRepository = eventRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public CatalogPage getCatalogPage(Integer year) {
        // Two queries: all events (for the year buttons) and only the selected year's videos.
        List<Event> events = eventRepository.findAllByOrderByYearDesc();
        if (events.isEmpty()) {
            return CatalogPage.empty();
        }

        Event selected = year == null
                ? events.getFirst() // newest year
                : events.stream()
                .filter(event -> event.getYear() == year)
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Der er ingen videoer fra " + year));

        // Hidden videos (user story #18) are not shown in the catalogue.
        List<Video> videos = videoRepository.findByEventAndHiddenFalse(selected);

        List<Integer> years = events.stream().map(Event::getYear).toList();
        return new CatalogPage(years, toGroup(selected, videos));
    }

    @Override
    @Transactional(readOnly = true)
    public CatalogPage getAllVideosPage() {
        // Two queries: all events and all visible videos, which are then split by year (unique per event).
        List<Event> events = eventRepository.findAllByOrderByYearDesc();
        if (events.isEmpty()) {
            return CatalogPage.empty();
        }

        Map<Integer, List<Video>> videosByYear = new HashMap<>();
        for (Video video : videoRepository.findAllByHiddenFalse()) {
            videosByYear.computeIfAbsent(video.getEvent().getYear(), year -> new ArrayList<>()).add(video);
        }

        List<YearVideoGroup> groups = events.stream()
                .map(event -> toGroup(event, videosByYear.getOrDefault(event.getYear(), List.of())))
                .toList();
        List<Integer> years = events.stream().map(Event::getYear).toList();
        return CatalogPage.all(years, groups);
    }

    private YearVideoGroup toGroup(Event event, List<Video> videos) {
        // Newest upload first, like on YouTube; videos not put online yet have no upload time and come last
        List<CatalogVideo> catalogVideos = videos.stream()
                .sorted(Comparator.comparing(Video::getPublishedAt, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(video -> video.getTitle().toLowerCase(Locale.ROOT)))
                .map(this::toCatalogVideo)
                .toList();

        return new YearVideoGroup(
                event.getId(),
                event.getYear(),
                event.getTitle(),
                event.getLocation(),
                event.getYearPassPrice(),
                catalogVideos);
    }

    private CatalogVideo toCatalogVideo(Video video) {
        List<SpeakerRef> speakers = video.getSpeakers().stream()
                .sorted(Comparator.comparing(Speaker::getName))
                .map(speaker -> new SpeakerRef(speaker.getId(), speaker.getName()))
                .toList();

        return new CatalogVideo(
                video.getId(),
                video.getTitle(),
                video.getDescription(),
                speakers,
                video.getDurationMinutes(),
                video.getPrice(),
                video.getThumbnailUrl(),
                video.isAvailable(),
                video.getViewCount(),
                video.getPublishedAt());
    }

    @Override
    @Transactional(readOnly = true)
    public VideoDetails getVideoDetails(Long videoId) {
        Video video = videoRepository.findById(videoId)
                .orElseThrow(() -> new NotFoundException("Video not found: " + videoId));
        return toVideoDetails(video);
    }

    private VideoDetails toVideoDetails(Video video) {
        List<SpeakerInfo> speakers = video.getSpeakers().stream()
                .map(this::describeSpeaker)
                .sorted(Comparator.comparing(SpeakerInfo::getText))
                .toList();

        return new VideoDetails(
                video.getId(),
                video.getTitle(),
                video.getDescription(),
                speakers,
                video.getDurationMinutes(),
                video.getPrice(),
                video.isAvailable(),
                video.getEvent().getTitle(),
                video.getEvent().getId(),
                video.getEvent().getYearPassPrice(),
                video.isHidden());
    }

    /**
     * The name (a link to the profile), and title and organisation as text (the bio is not shown).
     */
    private SpeakerInfo describeSpeaker(Speaker speaker) {
        return new SpeakerInfo(speaker.getId(), speaker.getName(), speaker.getRoleText());
    }


}
