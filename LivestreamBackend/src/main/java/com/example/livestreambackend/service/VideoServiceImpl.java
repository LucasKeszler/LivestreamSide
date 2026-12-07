package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.AdminVideoRow;
import com.example.livestreambackend.dto.SpeakerRef;
import com.example.livestreambackend.dto.VideoForm;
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
                             BigDecimal price, String thumbnailUrl, List<Long> speakerIds,
                             String videoReference) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new NotFoundException("Eventet findes ikke"));

        List<Speaker> speakers = findSpeakers(speakerIds);

        String reference = blankToNull(videoReference);
        if (reference != null && videoRepository.existsByVideoReference(reference)) {
            throw new VideoReferenceAlreadyInUseException("Video-referencen bruges allerede af en anden video");
        }

        // Only the reference to the video service is stored, never the file itself.
        Video video = new Video(title.trim(), blankToNull(description), durationMinutes, price,
                blankToNull(thumbnailUrl), event, reference);

        for (Speaker speaker : speakers) {
            video.addSpeaker(speaker);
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

    @Override
    @Transactional(readOnly = true)
    public VideoForm getEditForm(Long videoId) {
        Video video = findVideoWithSpeakers(videoId);
        VideoForm form = new VideoForm();
        form.setEventId(video.getEvent().getId());
        form.setTitle(video.getTitle());
        form.setDescription(video.getDescription());
        form.setDurationMinutes(video.getDurationMinutes());
        form.setPrice(video.getPrice());
        form.setThumbnailUrl(video.getThumbnailUrl());
        form.setSpeakerIds(new ArrayList<>(video.getSpeakers().stream()
                .sorted(Comparator.comparing(Speaker::getName))
                .map(Speaker::getId)
                .toList()));
        form.setVideoReference(video.getVideoReference());
        return form;
    }

    @Override
    @Transactional(readOnly = true)
    public AdminVideoRow getAdminRow(Long videoId) {
        return toRow(findVideoWithSpeakers(videoId));
    }

    @Override
    @Transactional
    public void updateVideo(Long videoId, String title, String description, Integer durationMinutes,
                            BigDecimal price, String thumbnailUrl, List<Long> speakerIds,
                            String videoReference) {
        Video video = findVideoWithSpeakers(videoId);
        List<Speaker> speakers = findSpeakers(speakerIds);

        String reference = blankToNull(videoReference);
        if (reference != null && videoRepository.existsByVideoReferenceAndIdNot(reference, videoId)) {
            throw new VideoReferenceAlreadyInUseException("Video-referencen bruges allerede af en anden video");
        }

        video.editDetails(title.trim(), blankToNull(description), durationMinutes, price, blankToNull(thumbnailUrl));
        video.replaceSpeakers(speakers);
        video.attachVideo(reference);

        try {
            // Flush now, so a UNIQUE violation from a simultaneous save is caught here and not after the method.
            videoRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new VideoReferenceAlreadyInUseException("Video-referencen bruges allerede af en anden video");
        }
    }

    @Override
    @Transactional
    public void setHidden(Long videoId, boolean hidden) {
        Video video = videoRepository.findById(videoId)
                .orElseThrow(() -> new NotFoundException("Videoen findes ikke"));
        // Saved automatically at the end of the transaction (dirty checking)
        if (hidden) {
            video.hide();
        } else {
            video.show();
        }
    }

    private Video findVideoWithSpeakers(Long videoId) {
        return videoRepository.findWithEventAndSpeakersById(videoId)
                .orElseThrow(() -> new NotFoundException("Videoen findes ikke"));
    }

    /**
     * The chosen speaker profiles. Each id is used once, in the order chosen.
     * The form already requires at least one; this guard protects the rule if the service is called from elsewhere.
     */
    private List<Speaker> findSpeakers(List<Long> speakerIds) {
        List<Long> ids = speakerIds == null ? List.of()
                : speakerIds.stream().filter(Objects::nonNull).distinct().toList();
        if (ids.isEmpty()) {
            throw new IllegalArgumentException("Vælg mindst én taler");
        }

        Map<Long, Speaker> byId = new HashMap<>();
        for (Speaker speaker : speakerRepository.findAllById(ids)) {
            byId.put(speaker.getId(), speaker);
        }
        if (byId.size() != ids.size()) {
            // A profile was deleted (or the id changed by hand) after the page was loaded
            throw new IllegalArgumentException("En af de valgte talere findes ikke længere");
        }
        return ids.stream().map(byId::get).toList();
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private AdminVideoRow toRow(Video video) {
        List<SpeakerRef> speakers = video.getSpeakers().stream()
                .sorted(Comparator.comparing(Speaker::getName))
                .map(speaker -> new SpeakerRef(speaker.getId(), speaker.getName()))
                .toList();

        return new AdminVideoRow(
                video.getId(),
                video.getTitle(),
                video.getEvent().getYear(),
                video.getEvent().getTitle(),
                speakers,
                video.getPrice(),
                video.isAvailable(),
                video.isHidden());
    }
}
