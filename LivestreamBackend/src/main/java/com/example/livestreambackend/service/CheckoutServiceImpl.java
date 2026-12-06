package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.CheckoutSummary;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.model.Event;
import com.example.livestreambackend.model.Video;
import com.example.livestreambackend.repository.EventRepository;
import com.example.livestreambackend.repository.VideoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CheckoutServiceImpl implements CheckoutService {

    private final VideoRepository videoRepository;
    private final EventRepository eventRepository;

    public CheckoutServiceImpl(VideoRepository videoRepository, EventRepository eventRepository) {
        this.videoRepository = videoRepository;
        this.eventRepository = eventRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public CheckoutSummary getVideoSummary(Long videoId) {
        Video video = videoRepository.findById(videoId)
                // Hidden videos (user story #18) are not for sale, so their checkout page does not exist either
                .filter(found -> !found.isHidden())
                .orElseThrow(() -> new NotFoundException("Video not found: " + videoId));
        return new CheckoutSummary("Video", video.getTitle(), video.getEvent().getTitle(), video.getPrice());
    }

    @Override
    @Transactional(readOnly = true)
    public CheckoutSummary getYearPassSummary(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new NotFoundException("Event not found: " + eventId));
        return new CheckoutSummary("Årspas", "Årspas " + event.getYear(),
                "Adgang til alle videoer fra " + event.getTitle(), event.getYearPassPrice());
    }
}
