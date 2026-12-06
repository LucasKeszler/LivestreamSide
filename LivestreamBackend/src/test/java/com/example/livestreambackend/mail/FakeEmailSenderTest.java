package com.example.livestreambackend.mail;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class FakeEmailSenderTest {

    private final FakeEmailSender sender = new FakeEmailSender();

    @Test
    void findSentTo_returnsOnlyThatAddressesMails_newestFirst() {
        sender.send("mads@example.com", "Første", "a");
        sender.send("lucas@example.com", "Andens", "b");
        sender.send("mads@example.com", "Anden", "c");

        List<SentEmail> mails = sender.findSentTo("mads@example.com");

        assertThat(mails).extracting(SentEmail::subject).containsExactly("Anden", "Første");
    }

    @Test
    void keepsOnlyTheNewestMails() {
        for (int i = 0; i <= FakeEmailSender.MAX_STORED_EMAILS; i++) {
            sender.send("mads@example.com", "Mail " + i, "x");
        }

        List<SentEmail> mails = sender.findSentTo("mads@example.com");

        assertThat(mails).hasSize(FakeEmailSender.MAX_STORED_EMAILS);
        assertThat(mails.getFirst().subject()).isEqualTo("Mail " + FakeEmailSender.MAX_STORED_EMAILS);
    }
}
