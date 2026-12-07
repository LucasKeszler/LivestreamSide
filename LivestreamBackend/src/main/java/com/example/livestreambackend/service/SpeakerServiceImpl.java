package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.AdminSpeakerRow;
import com.example.livestreambackend.dto.SpeakerForm;
import com.example.livestreambackend.dto.SpeakerOption;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.exception.SpeakerAlreadyExistsException;
import com.example.livestreambackend.exception.SpeakerEmailInUseException;
import com.example.livestreambackend.model.Account;
import com.example.livestreambackend.model.Speaker;
import com.example.livestreambackend.model.Video;
import com.example.livestreambackend.repository.AccountRepository;
import com.example.livestreambackend.repository.SpeakerRepository;
import com.example.livestreambackend.repository.VideoRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SpeakerServiceImpl implements SpeakerService {

    private static final String NAME_IN_USE = "Der findes allerede en taler med det navn";
    private static final String EMAIL_IN_USE = "En anden taler har allerede denne e-mail";

    private final SpeakerRepository speakerRepository;
    private final VideoRepository videoRepository;
    private final AccountRepository accountRepository;
    private final SpeakerAccountService speakerAccountService;

    public SpeakerServiceImpl(SpeakerRepository speakerRepository, VideoRepository videoRepository,
                              AccountRepository accountRepository, SpeakerAccountService speakerAccountService) {
        this.speakerRepository = speakerRepository;
        this.videoRepository = videoRepository;
        this.accountRepository = accountRepository;
        this.speakerAccountService = speakerAccountService;
    }

    @Override
    @Transactional
    public Speaker createSpeaker(SpeakerForm form) {
        String name = form.getName().trim();
        if (speakerRepository.existsByNameIgnoreCase(name)) {
            throw new SpeakerAlreadyExistsException(NAME_IN_USE);
        }
        String email = normalizeEmail(form.getEmail());
        if (email != null && speakerRepository.existsByEmail(email)) {
            throw new SpeakerEmailInUseException(EMAIL_IN_USE);
        }

        Speaker speaker = new Speaker(name, blankToNull(form.getTitle()),
                blankToNull(form.getOrganization()), blankToNull(form.getBio()), blankToNull(form.getPhotoUrl()));
        speaker.changeEmail(email);
        Speaker saved;
        try {
            saved = speakerRepository.saveAndFlush(speaker);
        } catch (DataIntegrityViolationException e) {
            // Two admins create the same name (or e-mail) at the same time: the UNIQUE constraint catches the last one.
            throw new SpeakerAlreadyExistsException(NAME_IN_USE);
        }
        // The speaker may already have a verified account with this e-mail
        speakerAccountService.linkIfAccountExists(saved);
        return saved;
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

        // Which speakers have their own account, found in one query
        Map<Long, String> linkedAccounts = new HashMap<>();
        for (Account account : accountRepository.findBySpeakerIsNotNull()) {
            linkedAccounts.put(account.getSpeaker().getId(), account.getEmail());
        }

        return speakerRepository.findAllByOrderByNameAsc().stream()
                .map(speaker -> new AdminSpeakerRow(speaker.getId(), speaker.getName(),
                        speaker.getRoleText(), videoCounts.getOrDefault(speaker.getId(), 0),
                        speaker.getEmail() != null, linkedAccounts.get(speaker.getId())))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SpeakerOption> findAllOptions() {
        return speakerRepository.findAllByOrderByNameAsc().stream()
                .map(speaker -> new SpeakerOption(speaker.getId(), speaker.getName(),
                        speaker.getRoleText()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SpeakerForm getEditForm(Long speakerId) {
        Speaker speaker = findSpeaker(speakerId);
        SpeakerForm form = new SpeakerForm();
        form.setName(speaker.getName());
        form.setTitle(speaker.getTitle());
        form.setOrganization(speaker.getOrganization());
        form.setBio(speaker.getBio());
        form.setPhotoUrl(speaker.getPhotoUrl());
        form.setEmail(speaker.getEmail());
        return form;
    }

    @Override
    @Transactional(readOnly = true)
    public String getLinkedAccountEmail(Long speakerId) {
        return accountRepository.findBySpeaker(findSpeaker(speakerId)).map(Account::getEmail).orElse(null);
    }

    @Override
    @Transactional
    public void updateSpeaker(Long speakerId, SpeakerForm form) {
        Speaker speaker = findSpeaker(speakerId);
        String name = form.getName().trim();
        if (speakerRepository.existsByNameIgnoreCaseAndIdNot(name, speakerId)) {
            throw new SpeakerAlreadyExistsException(NAME_IN_USE);
        }
        String email = normalizeEmail(form.getEmail());
        if (email != null && speakerRepository.existsByEmailAndIdNot(email, speakerId)) {
            throw new SpeakerEmailInUseException(EMAIL_IN_USE);
        }

        speaker.editDetails(name, blankToNull(form.getTitle()),
                blankToNull(form.getOrganization()), blankToNull(form.getBio()), blankToNull(form.getPhotoUrl()));
        speaker.changeEmail(email);
        try {
            // Flush now, so a UNIQUE violation from a simultaneous save is caught here and not after the method.
            speakerRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new SpeakerAlreadyExistsException(NAME_IN_USE);
        }
        // A new e-mail may belong to a speaker who already has a verified account
        speakerAccountService.linkIfAccountExists(speaker);
    }

    private Speaker findSpeaker(Long speakerId) {
        return speakerRepository.findById(speakerId)
                .orElseThrow(() -> new NotFoundException("Taleren findes ikke"));
    }

    private String normalizeEmail(String email) {
        return email == null || email.isBlank() ? null : Account.normalizeEmail(email);
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
