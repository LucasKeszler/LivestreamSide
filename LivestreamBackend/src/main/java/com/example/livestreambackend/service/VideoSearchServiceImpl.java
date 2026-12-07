package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.SpeakerDirectory;
import com.example.livestreambackend.dto.SpeakerListItem;
import com.example.livestreambackend.dto.SpeakerProfile;
import com.example.livestreambackend.dto.SpeakerRef;
import com.example.livestreambackend.dto.SpeakerSuggestion;
import com.example.livestreambackend.dto.SpeakerYear;
import com.example.livestreambackend.dto.VideoSearchResult;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.model.Event;
import com.example.livestreambackend.model.Speaker;
import com.example.livestreambackend.model.Video;
import com.example.livestreambackend.model.Account;
import com.example.livestreambackend.repository.AccountRepository;
import com.example.livestreambackend.repository.EventRepository;
import com.example.livestreambackend.repository.SpeakerRepository;
import com.example.livestreambackend.repository.VideoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class VideoSearchServiceImpl implements VideoSearchService {

    private static final Locale DANISH = Locale.of("da", "DK");

    private final VideoRepository videoRepository;
    private final EventRepository eventRepository;
    private final SpeakerRepository speakerRepository;
    private final AccountRepository accountRepository;

    public VideoSearchServiceImpl(VideoRepository videoRepository, EventRepository eventRepository,
                                  SpeakerRepository speakerRepository, AccountRepository accountRepository) {
        this.videoRepository = videoRepository;
        this.eventRepository = eventRepository;
        this.speakerRepository = speakerRepository;
        this.accountRepository = accountRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<VideoSearchResult> search(String query, Integer year) {
        String text = normalize(query);

        // Hidden videos (user story #18) cannot be found.
        return videoRepository.findAllByHiddenFalse().stream()
                .filter(video -> year == null || video.getEvent().getYear() == year)
                .filter(video -> text.isEmpty() || matchesText(video, text))
                .sorted(Comparator
                        .comparing((Video video) -> video.getEvent().getYear()).reversed()
                        .thenComparing(video -> video.getTitle().toLowerCase(Locale.ROOT)))
                .map(this::toResult)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SpeakerSuggestion> searchSpeakers(String query) {
        String text = normalize(query);
        if (text.isEmpty()) {
            return List.of();
        }

        // Count each matching speaker's visible videos. Hidden videos (user story #18) do not count,
        // so a speaker who is only in hidden videos is not found.
        Map<Object, Speaker> speakers = new LinkedHashMap<>();
        Map<Object, Integer> videoCounts = new LinkedHashMap<>();
        for (Video video : videoRepository.findAllByHiddenFalse()) {
            for (Speaker speaker : video.getSpeakers()) {
                if (contains(speaker.getName(), text)) {
                    speakers.putIfAbsent(key(speaker), speaker);
                    videoCounts.merge(key(speaker), 1, Integer::sum);
                }
            }
        }

        Set<Long> verified = verifiedSpeakerIds();
        return speakers.entrySet().stream()
                .sorted(Comparator.comparing(entry -> entry.getValue().getName().toLowerCase(Locale.ROOT)))
                .limit(MAX_SPEAKER_SUGGESTIONS)
                .map(entry -> new SpeakerSuggestion(entry.getValue().getId(), entry.getValue().getName(), entry.getValue().getPhotoUrl(),
                        videoCounts.get(entry.getKey()), verified.contains(entry.getValue().getId())))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SpeakerProfile getSpeakerProfile(Long speakerId) {
        Speaker speaker = speakerRepository.findById(speakerId)
                .orElseThrow(() -> new NotFoundException("Taleren findes ikke"));

        // The speaker's visible videos, newest year first and then by title (same order as the search)
        List<Video> videos = videoRepository.findAllByHiddenFalse().stream()
                .filter(video -> video.getSpeakers().stream().anyMatch(s -> speakerId.equals(s.getId())))
                .sorted(Comparator
                        .comparing((Video video) -> video.getEvent().getYear()).reversed()
                        .thenComparing(video -> video.getTitle().toLowerCase(Locale.ROOT)))
                .toList();

        // One group per Folkemøde; the list is already sorted, so the groups keep that order
        Map<Integer, List<Video>> byYear = new LinkedHashMap<>();
        for (Video video : videos) {
            byYear.computeIfAbsent(video.getEvent().getYear(), year -> new java.util.ArrayList<>()).add(video);
        }
        List<SpeakerYear> years = byYear.values().stream()
                .map(yearVideos -> new SpeakerYear(
                        yearVideos.getFirst().getEvent().getYear(),
                        yearVideos.getFirst().getEvent().getTitle(),
                        yearVideos.stream().map(this::toResult).toList()))
                .toList();

        return new SpeakerProfile(speaker.getId(), speaker.getName(),
                speaker.getRoleText(), speaker.getBio(),
                speaker.getPhotoUrl(), years, accountRepository.existsBySpeaker(speaker));
    }

    @Override
    @Transactional(readOnly = true)
    public SpeakerDirectory getSpeakerDirectory(String letter) {
        // Count each speaker's visible videos, like the search suggestions (hidden videos do not count)
        Map<Object, Speaker> speakers = new LinkedHashMap<>();
        Map<Object, Integer> videoCounts = new LinkedHashMap<>();
        for (Video video : videoRepository.findAllByHiddenFalse()) {
            for (Speaker speaker : video.getSpeakers()) {
                speakers.putIfAbsent(key(speaker), speaker);
                videoCounts.merge(key(speaker), 1, Integer::sum);
            }
        }
        // Every speaker profile is listed, also one the admin has just created and not added to a video yet
        for (Speaker speaker : speakerRepository.findAll()) {
            speakers.putIfAbsent(key(speaker), speaker);
        }

        String selected = letter == null || letter.isBlank() ? null : letter.trim().toUpperCase(DANISH);
        // Which letters have speakers (the others are greyed out in the filter)
        java.util.Set<String> available = new java.util.HashSet<>();
        for (Speaker speaker : speakers.values()) {
            available.add(firstLetter(speaker.getName()));
        }
        // Danish order, so Æ, Ø and Å come after Z
        java.text.Collator danish = java.text.Collator.getInstance(DANISH);

        Set<Long> verified = verifiedSpeakerIds();
        List<SpeakerListItem> items = speakers.entrySet().stream()
                .filter(entry -> selected == null || selected.equals(firstLetter(entry.getValue().getName())))
                .sorted(Comparator.comparing(entry -> entry.getValue().getName(), danish))
                .map(entry -> new SpeakerListItem(entry.getValue().getId(), entry.getValue().getName(),
                        entry.getValue().getRoleText(), entry.getValue().getPhotoUrl(),
                        videoCounts.getOrDefault(entry.getKey(), 0), verified.contains(entry.getValue().getId())))
                .toList();

        return new SpeakerDirectory(available, selected, items);
    }

    /**
     * The ids of the speaker profiles that are linked to an account (verified speakers, blue check mark).
     */
    private Set<Long> verifiedSpeakerIds() {
        return accountRepository.findBySpeakerIsNotNull().stream()
                .map(Account::getSpeaker)
                .map(Speaker::getId)
                .collect(Collectors.toSet());
    }

    /**
     * The first letter of the name in upper case, e.g. "A" for "anna Holm"; "#" for a name without one.
     */
    private String firstLetter(String name) {
        String trimmed = name == null ? "" : name.trim();
        if (trimmed.isEmpty() || !Character.isLetter(trimmed.charAt(0))) {
            return "#";
        }
        return trimmed.substring(0, 1).toUpperCase(DANISH);
    }

    /**
     * The speaker's id; a speaker that is not saved yet (no id) is its own key.
     */
    private Object key(Speaker speaker) {
        return speaker.getId() != null ? speaker.getId() : speaker;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Integer> getAvailableYears() {
        return eventRepository.findAllByOrderByYearDesc().stream()
                .map(Event::getYear)
                .toList();
    }

    /**
     * True if the title or any speaker's name contains the text.
     */
    private boolean matchesText(Video video, String text) {
        if (contains(video.getTitle(), text)) {
            return true;
        }
        return video.getSpeakers().stream()
                .anyMatch(speaker -> contains(speaker.getName(), text));
    }

    private boolean contains(String value, String text) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(text);
    }

    /**
     * Trims and lower-cases the search text; null becomes "".
     */
    private String normalize(String query) {
        return query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
    }

    private VideoSearchResult toResult(Video video) {
        List<SpeakerRef> speakers = video.getSpeakers().stream()
                .sorted(Comparator.comparing(Speaker::getName))
                .map(speaker -> new SpeakerRef(speaker.getId(), speaker.getName()))
                .toList();

        return new VideoSearchResult(
                video.getId(),
                video.getEvent().getId(),
                video.getTitle(),
                video.getEvent().getYear(),
                video.getEvent().getTitle(),
                speakers,
                video.getPrice(),
                video.isAvailable(),
                video.getThumbnailUrl(),
                video.getViewCount(),
                video.getPublishedAt());
    }
}
