package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.AdminSpeakerRow;
import com.example.livestreambackend.dto.SpeakerForm;
import com.example.livestreambackend.dto.SpeakerOption;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.exception.SpeakerAlreadyExistsException;
import com.example.livestreambackend.model.Speaker;
import com.example.livestreambackend.model.Video;
import com.example.livestreambackend.repository.SpeakerRepository;
import com.example.livestreambackend.repository.VideoRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SpeakerServiceImpl implements SpeakerService {

    private static final String NAME_IN_USE = "Der findes allerede en taler med det navn";

    private final SpeakerRepository speakerRepository;
    private final VideoRepository videoRepository;

    public SpeakerServiceImpl(SpeakerRepository speakerRepository, VideoRepository videoRepository) {
        this.speakerRepository = speakerRepository;
        this.videoRepository = videoRepository;
    }

    @Override
    @Transactional
    public Speaker createSpeaker(SpeakerForm form) {
        String name = form.getName().trim();
        if (speakerRepository.existsByNameIgnoreCase(name)) {
            throw new SpeakerAlreadyExistsException(NAME_IN_USE);
        }

        Speaker speaker = new Speaker(name, form.getBirthDate(), blankToNull(form.getTitle()),
                blankToNull(form.getOrganization()), blankToNull(form.getBio()), blankToNull(form.getPhotoUrl()));
        try {
            return speakerRepository.saveAndFlush(speaker);
        } catch (DataIntegrityViolationException e) {
            // Two admins create the same name at the same time: the UNIQUE constraint catches the last one.
            throw new SpeakerAlreadyExistsException(NAME_IN_USE);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminSpeakerRow> findAllForAdmin() {
        // How many videos each speaker is in, counted in one query (hidden videos count here, it is admin)
        Map<Long, Integer> videoCounts = new HashMap<>();
        for (Video video : videoRepository.findAllBy()) {
            for (Speaker speaker : video.getSpeakers()) {
                videoCounts.merge(speaker.getId(), 1, Integer::sum);
            }
        }

        LocalDate today = LocalDate.now();
        return speakerRepository.findAllByOrderByNameAsc().stream()
                .map(speaker -> new AdminSpeakerRow(speaker.getId(), speaker.getName(), speaker.getAge(today),
                        speaker.getRoleText(), videoCounts.getOrDefault(speaker.getId(), 0)))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SpeakerOption> findAllOptions() {
        LocalDate today = LocalDate.now();
        return speakerRepository.findAllByOrderByNameAsc().stream()
                .map(speaker -> new SpeakerOption(speaker.getId(), speaker.getName(), speaker.getAge(today),
                        speaker.getRoleText()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SpeakerForm getEditForm(Long speakerId) {
        Speaker speaker = findSpeaker(speakerId);
        SpeakerForm form = new SpeakerForm();
        form.setName(speaker.getName());
        form.setBirthDate(speaker.getBirthDate());
        form.setTitle(speaker.getTitle());
        form.setOrganization(speaker.getOrganization());
        form.setBio(speaker.getBio());
        form.setPhotoUrl(speaker.getPhotoUrl());
        return form;
    }

    @Override
    @Transactional
    public void updateSpeaker(Long speakerId, SpeakerForm form) {
        Speaker speaker = findSpeaker(speakerId);
        String name = form.getName().trim();
        if (speakerRepository.existsByNameIgnoreCaseAndIdNot(name, speakerId)) {
            throw new SpeakerAlreadyExistsException(NAME_IN_USE);
        }

        speaker.editDetails(name, form.getBirthDate(), blankToNull(form.getTitle()),
                blankToNull(form.getOrganization()), blankToNull(form.getBio()), blankToNull(form.getPhotoUrl()));
        try {
            // Flush now, so a UNIQUE violation from a simultaneous save is caught here and not after the method.
            speakerRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new SpeakerAlreadyExistsException(NAME_IN_USE);
        }
    }

    private Speaker findSpeaker(Long speakerId) {
        return speakerRepository.findById(speakerId)
                .orElseThrow(() -> new NotFoundException("Taleren findes ikke"));
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
