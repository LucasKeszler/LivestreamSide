package com.example.livestreambackend.mail;

import java.time.LocalDateTime;

/**
 * One mail "sent" by {@link FakeEmailSender}, shown in the test mailbox.
 */
public record SentEmail(String to, String subject, String body, LocalDateTime sentAt) {
}
