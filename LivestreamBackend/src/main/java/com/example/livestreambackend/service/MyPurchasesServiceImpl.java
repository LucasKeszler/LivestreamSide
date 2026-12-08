package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.ActiveYearPass;
import com.example.livestreambackend.dto.LibraryVideo;
import com.example.livestreambackend.dto.PurchaseOverview;
import com.example.livestreambackend.dto.PurchaseRow;
import com.example.livestreambackend.dto.SpeakerRef;
import com.example.livestreambackend.model.Event;
import com.example.livestreambackend.model.Purchase;
import com.example.livestreambackend.model.PurchaseType;
import com.example.livestreambackend.model.Speaker;
import com.example.livestreambackend.model.Video;
import com.example.livestreambackend.repository.VideoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Bygger "Mine køb"-oversigten ovenpå PurchaseService.
 * Afhænger kun af PurchaseService-interfacet, så købslogikken kan ændres
 * uden at denne side skal røres, og omvendt.
 */
@Service
public class MyPurchasesServiceImpl implements MyPurchasesService {

    private final PurchaseService purchaseService;
    private final VideoRepository videoRepository;

    public MyPurchasesServiceImpl(PurchaseService purchaseService, VideoRepository videoRepository) {
        this.purchaseService = purchaseService;
        this.videoRepository = videoRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PurchaseOverview getOverview(String email) {
        List<Purchase> purchases = purchaseService.getPurchases(email);

        List<ActiveYearPass> yearPasses = purchases.stream()
                .filter(purchase -> purchase.getType() == PurchaseType.YEAR_PASS && purchase.isPaid())
                .map(this::toActiveYearPass)
                .sorted(Comparator.comparingInt(ActiveYearPass::getYear).reversed())
                .toList();

        List<PurchaseRow> rows = purchases.stream()
                .filter(Purchase::isPaid)
                .sorted(Comparator.comparing(Purchase::getPurchasedAt).reversed())
                .map(this::toRow)
                .toList();

        return new PurchaseOverview(yearPasses, rows, toLibrary(purchases));
    }

    /**
     * Every video the customer can watch: the videos bought on their own, plus all visible videos of each
     * year pass's event (also the ones uploaded after the pass was bought). A video that is both bought and
     * in a year pass is shown once, as bought. Newest year first, then by title.
     */
    private List<LibraryVideo> toLibrary(List<Purchase> purchases) {
        Map<Object, LibraryVideo> library = new LinkedHashMap<>();

        purchases.stream()
                .filter(purchase -> purchase.getType() == PurchaseType.SINGLE_VIDEO && purchase.isPaid())
                .forEach(purchase -> library.putIfAbsent(key(purchase.getVideo()),
                        toLibraryVideo(purchase.getVideo(), purchase.getPurchasedAt())));

        purchases.stream()
                .filter(purchase -> purchase.getType() == PurchaseType.YEAR_PASS && purchase.isPaid())
                .flatMap(purchase -> videoRepository.findByEventAndHiddenFalse(purchase.getEvent()).stream())
                .forEach(video -> library.putIfAbsent(key(video), toLibraryVideo(video, null)));

        return library.values().stream()
                .sorted(Comparator.comparingInt(LibraryVideo::getEventYear).reversed()
                        .thenComparing(video -> video.getTitle().toLowerCase(Locale.ROOT)))
                .toList();
    }

    /**
     * The video's id; a video that is not saved yet (no id) is its own key.
     */
    private Object key(Video video) {
        return video.getId() != null ? video.getId() : video;
    }

    private LibraryVideo toLibraryVideo(Video video, LocalDateTime purchasedAt) {
        return new LibraryVideo(video.getId(), video.getTitle(), speakerRefs(video), video.getDescription(),
                video.getDurationMinutes(), video.getThumbnailUrl(), video.isAvailable(),
                video.getEvent().getYear(), purchasedAt);
    }

    /**
     * The video's speakers sorted by name, with id so the names can link to their profiles.
     */
    private List<SpeakerRef> speakerRefs(Video video) {
        return video.getSpeakers().stream()
                .sorted(Comparator.comparing(Speaker::getName))
                .map(speaker -> new SpeakerRef(speaker.getId(), speaker.getName()))
                .toList();
    }

    private ActiveYearPass toActiveYearPass(Purchase purchase) {
        Event event = purchase.getEvent();
        return new ActiveYearPass(event.getYear(), event.getTitle(), event.getLocation(),
                purchase.getAmount(), purchase.getPurchasedAt());
    }

    private PurchaseRow toRow(Purchase purchase) {
        if (purchase.getType() == PurchaseType.YEAR_PASS) {
            Event event = purchase.getEvent();
            return PurchaseRow.ofYearPass(purchase.getPurchasedAt(), event.getTitle(),
                    purchase.getAmount(), event.getYear());
        }
        return PurchaseRow.ofVideo(purchase.getPurchasedAt(), purchase.getVideo().getTitle(),
                purchase.getAmount(), purchase.getVideo().getId(), purchase.getVideo().getThumbnailUrl(),
                speakerRefs(purchase.getVideo()));
    }
}
