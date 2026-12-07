package com.example.livestreambackend.dto;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * How long ago something happened, written like on YouTube: "for 3 dage siden", "for 33 uger siden", "for 1 år siden".
 */
public final class TimeAgo {

    private TimeAgo() {
    }

    /**
     * @return null when the time is unknown (e.g. a video that is not put online yet)
     */
    public static String label(LocalDateTime then, LocalDateTime now) {
        if (then == null) {
            return null;
        }
        Duration duration = Duration.between(then, now);
        long minutes = duration.toMinutes();
        if (minutes < 1) {
            return "lige nu";
        }
        if (minutes < 60) {
            return ago(minutes, "minut", "minutter");
        }
        long hours = duration.toHours();
        if (hours < 24) {
            return ago(hours, "time", "timer");
        }
        long days = duration.toDays();
        if (days < 7) {
            return ago(days, "dag", "dage");
        }
        if (days < 365) {
            return ago(days / 7, "uge", "uger");
        }
        return ago(days / 365, "år", "år");
    }

    private static String ago(long amount, String singular, String plural) {
        return "for " + amount + " " + (amount == 1 ? singular : plural) + " siden";
    }
}
