package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.VideoPlayback;
import com.example.livestreambackend.dto.VideoPlayback.AccessType;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.model.Purchase;
import com.example.livestreambackend.model.PurchaseType;
import com.example.livestreambackend.model.Role;
import com.example.livestreambackend.model.Video;
import com.example.livestreambackend.model.Account;
import com.example.livestreambackend.repository.AccountRepository;
import com.example.livestreambackend.repository.VideoRepository;
import com.example.livestreambackend.streaming.VideoProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Decides whether the customer may play a video, and only then asks the
 * {@link VideoProvider} for a signed link.
 * <p>
 * The access rule itself is not repeated here: it is {@link PurchaseService#hasAccessToVideo},
 * so there is one place that decides who may watch what. This class only works out
 * whether the access comes from a single purchase or a year pass, for the page to show.
 */
@Service
public class VideoPlaybackServiceImpl implements VideoPlaybackService {

    private final VideoRepository videoRepository;
    private final PurchaseService purchaseService;
    private final VideoProvider videoProvider;
    private final AccountRepository accountRepository;

    public VideoPlaybackServiceImpl(VideoRepository videoRepository,
                                    PurchaseService purchaseService,
                                    VideoProvider videoProvider,
                                    AccountRepository accountRepository) {
        this.videoRepository = videoRepository;
        this.purchaseService = purchaseService;
        this.videoProvider = videoProvider;
        this.accountRepository = accountRepository;
    }

    @Override
    @Transactional
    public VideoPlayback getPlayback(String email, Long videoId) {
        Video video = videoRepository.findById(videoId)
                .orElseThrow(() -> new NotFoundException("Video not found: " + videoId));

        AccessType accessType = purchaseService.hasAccessToVideo(email, videoId)
                ? findAccessType(email, video)
                : AccessType.NONE;

        // A hidden video (user story #18) only exists for those who can still watch it,
        // so others do not get a locked player with buy links that lead nowhere.
        if (video.isHidden() && accessType == AccessType.NONE) {
            throw new NotFoundException("Video not found: " + videoId);
        }

        // The link is only created after access has been checked, so it never reaches a customer without access.
        String playbackUrl = accessType != AccessType.NONE && video.isAvailable()
                ? videoProvider.createPlaybackUrl(video.getVideoReference())
                : null;

        // Only a real playback counts as a view (saved by dirty checking at the end of the transaction)
        if (playbackUrl != null) {
            video.registerView();
        }

        return new VideoPlayback(video.getId(), video.getTitle(), video.getEvent().getId(),
                video.getEvent().getYear(), video.getEvent().getTitle(),
                accessType, video.isAvailable(), playbackUrl);
    }

    /**
     * Admin first; a year pass is shown before a single purchase, because it covers the whole year.
     */
    private AccessType findAccessType(String email, Video video) {
        boolean admin = accountRepository.findByEmail(Account.normalizeEmail(email))
                .map(account -> account.getRole() == Role.ADMIN)
                .orElse(false);
        if (admin) {
            return AccessType.ADMIN;
        }

        List<Purchase> paidPurchases = purchaseService.getPurchases(email).stream()
                .filter(Purchase::isPaid)
                .toList();

        boolean viaYearPass = paidPurchases.stream()
                .anyMatch(purchase -> purchase.getType() == PurchaseType.YEAR_PASS
                        && purchase.getEvent().getId().equals(video.getEvent().getId()));

        return viaYearPass ? AccessType.YEAR_PASS : AccessType.SINGLE_VIDEO;
    }
}
