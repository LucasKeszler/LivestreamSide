package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.AdminVideoRow;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.exception.VideoReferenceAlreadyInUseException;
import com.example.livestreambackend.model.Event;
import com.example.livestreambackend.model.Speaker;
import com.example.livestreambackend.model.Video;
import com.example.livestreambackend.repository.EventRepository;
import com.example.livestreambackend.repository.SpeakerRepository;
import com.example.livestreambackend.repository.VideoRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
public class VideoServiceImpl implements VideoService {

    private final VideoRepository videoRepository;
    private final EventRepository eventRepository;
    private final SpeakerRepository speakerRepository;

    public VideoServiceImpl(VideoRepository videoRepository,
                            EventRepository eventRepository,
                            SpeakerRepository speakerRepository) {
        this.videoRepository = videoRepository;
        this.eventRepository = eventRepository;
        this.speakerRepository = speakerRepository;
    }

    @Override
    @Transactional
    public Video createVideo(Long eventId, String title, String description, Integer durationMinutes,
                             BigDecimal price, String thumbnailUrl, List<String> speakerNames,
                             String videoReference) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new NotFoundException("Eventet findes ikke"));

        List<String> names = cleanNames(speakerNames);
        if (names.isEmpty()) {
            // The form already checks this; this guard protects the rule if the service is called from elsewhere.
            throw new IllegalArgumentException("Angiv mindst én taler");
        }

        String reference = blankToNull(videoReference);
        if (reference != null && videoRepository.existsByVideoReference(reference)) {
            throw new VideoReferenceAlreadyInUseException("Video-referencen bruges allerede af en anden video");
        }

        // Only the reference to the video service is stored, never the file itself.
        Video video = new Video(title.trim(), blankToNull(description), durationMinutes, price,
                blankToNull(thumbnailUrl), event, reference);

        for (String name : names) {
            video.addSpeaker(findOrCreateSpeaker(name));
        }

        try {
            return videoRepository.saveAndFlush(video);
        } catch (DataIntegrityViolationException e) {
            // Two admins save the same reference at the same time: the UNIQUE constraint catches the last one.
            throw new VideoReferenceAlreadyInUseException("Video-referencen bruges allerede af en anden video");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminVideoRow> findAllForAdmin() {
        return videoRepository.findAllBy().stream()
                .sorted(Comparator
                        .comparing((Video video) -> video.getEvent().getYear()).reversed()
                        .thenComparing(video -> video.getTitle().toLowerCase(Locale.ROOT)))
                .map(this::toRow)
                .toList();
    }

    /** Trims the names, drops empty ones and keeps each name once (ignoring case), in the order typed. */
    private List<String> cleanNames(List<String> speakerNames) {
        Map<String, String> byLowerCase = new LinkedHashMap<>();
        for (String name : speakerNames) {
            String trimmed = name == null ? "" : name.trim();
            if (!trimmed.isEmpty()) {
                byLowerCase.putIfAbsent(trimmed.toLowerCase(Locale.ROOT), trimmed);
            }
        }
        return new ArrayList<>(byLowerCase.values());
    }

    /** Reuses an existing speaker with the same name, so one person is not stored twice. */
    private Speaker findOrCreateSpeaker(String name) {
        return speakerRepository.findFirstByNameIgnoreCase(name)
                .orElseGet(() -> speakerRepository.save(new Speaker(name)));
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private AdminVideoRow toRow(Video video) {
        List<String> speakerNames = video.getSpeakers().stream()
                .map(Speaker::getName)
                .sorted()
                .toList();

        return new AdminVideoRow(
                video.getId(),
                video.getTitle(),
                video.getEvent().getYear(),
                video.getEvent().getTitle(),
                speakerNames,
                video.getPrice(),
                video.isAvailable());
    }
}
