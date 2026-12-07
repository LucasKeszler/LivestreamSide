package com.example.livestreambackend.dto;

/**
 * Formats a video's length like YouTube does on its thumbnails: 45 minutes is "45:00", 90 minutes is "1:30:00".
 * We only store whole minutes, so the seconds are always 00.
 */
public final class VideoDuration {

    private VideoDuration() {
    }

    /**
     * @param minutes the length in minutes, or null if it is not known
     * @return e.g. "45:00" or "1:30:00"; null if the length is unknown or not positive
     */
    public static String label(Integer minutes) {
        if (minutes == null || minutes <= 0) {
            return null;
        }
        int hours = minutes / 60;
        int rest = minutes % 60;
        return hours == 0 ? rest + ":00" : String.format("%d:%02d:00", hours, rest);
    }
}
