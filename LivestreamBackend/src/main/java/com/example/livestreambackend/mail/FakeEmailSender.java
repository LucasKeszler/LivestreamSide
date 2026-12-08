package com.example.livestreambackend.mail;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;

/**
 * Test version of {@link EmailSender}, used for the demo until a real mail service is connected.
 * <p>
 * It sends nothing. The mail is written to the log and kept in memory, so the customer can read it
 * on the test mailbox page ({@code /test-mailbox}). The mails are lost when the app restarts.
 */
@Component
public class FakeEmailSender implements EmailSender {

    private static final Logger log = LoggerFactory.getLogger(FakeEmailSender.class);

    /**
     * Only the newest mails are kept, so the memory use stays small.
     */
    static final int MAX_STORED_EMAILS = 100;

    private final Deque<SentEmail> sentEmails = new ConcurrentLinkedDeque<>();

    @Override
    public void send(String to, String subject, String body) {
        sentEmails.addFirst(new SentEmail(to, subject, body, LocalDateTime.now()));
        while (sentEmails.size() > MAX_STORED_EMAILS) {
            sentEmails.pollLast();
        }
        log.info("Test mail to {}: {}\n{}", to, subject, body);
    }

    /**
     * The mails sent to one address, newest first.
     */
    public List<SentEmail> findSentTo(String email) {
        return sentEmails.stream()
                .filter(mail -> mail.to().equalsIgnoreCase(email))
                .toList();
    }
}
