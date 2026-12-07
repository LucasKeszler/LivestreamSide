package com.example.livestreambackend.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class NotificationTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 7, 12, 0);

    @Test
    void newNotification_isUnread_andMarkAsReadKeepsTheFirstTime() {
        Notification notification = new Notification(new Account("a@example.com", "A", "hash", Role.USER),
                "Titel", "Besked", "/my-talks", NOW);
        assertThat(notification.isRead()).isFalse();

        notification.markAsRead(NOW.plusMinutes(1));
        notification.markAsRead(NOW.plusMinutes(5));

        assertThat(notification.isRead()).isTrue();
        assertThat(notification.getReadAt()).isEqualTo(NOW.plusMinutes(1));
    }
}
