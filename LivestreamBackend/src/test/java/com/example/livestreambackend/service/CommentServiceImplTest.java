package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.CommentSection;
import com.example.livestreambackend.dto.CommentView;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.model.Account;
import com.example.livestreambackend.dto.ReportedComment;
import com.example.livestreambackend.model.Comment;
import com.example.livestreambackend.model.CommentLike;
import com.example.livestreambackend.model.CommentReport;
import com.example.livestreambackend.model.ReportReason;
import com.example.livestreambackend.model.Event;
import com.example.livestreambackend.model.Role;
import com.example.livestreambackend.model.Speaker;
import com.example.livestreambackend.model.Video;
import com.example.livestreambackend.repository.AccountRepository;
import com.example.livestreambackend.repository.CommentLikeRepository;
import com.example.livestreambackend.repository.CommentReportRepository;
import com.example.livestreambackend.repository.CommentRepository;
import com.example.livestreambackend.repository.VideoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class CommentServiceImplTest {

    private static final Instant NOW = Instant.parse("2026-06-12T10:00:00Z");
    private static final LocalDateTime LOCAL_NOW = LocalDateTime.ofInstant(NOW, ZoneOffset.UTC);

    private CommentRepository commentRepository;
    private CommentLikeRepository likeRepository;
    private CommentReportRepository reportRepository;
    private VideoRepository videoRepository;
    private AccountRepository accountRepository;
    private PurchaseService purchaseService;
    private NotificationService notificationService;
    private CommentService service;

    private Video video;
    private Speaker anna;
    private Account mads;
    private Account annaAccount;
    private Account admin;

    @BeforeEach
    void setUp() {
        commentRepository = mock(CommentRepository.class);
        likeRepository = mock(CommentLikeRepository.class);
        reportRepository = mock(CommentReportRepository.class);
        videoRepository = mock(VideoRepository.class);
        accountRepository = mock(AccountRepository.class);
        purchaseService = mock(PurchaseService.class);
        notificationService = mock(NotificationService.class);
        service = new CommentServiceImpl(commentRepository, likeRepository, reportRepository, videoRepository, accountRepository, purchaseService,
                notificationService, Clock.fixed(NOW, ZoneOffset.UTC));

        Event event = new Event("Folkemødet 2026", new BigDecimal("299.00"), "Allinge", 2026);
        video = new Video("Klimadebat", "Debat", 45, new BigDecimal("49.00"), null, event, "ref-1");
        ReflectionTestUtils.setField(video, "id", 1L);
        anna = new Speaker("Anna Holm");
        ReflectionTestUtils.setField(anna, "id", 7L);
        video.addSpeaker(anna);

        mads = account(10L, "mads@example.com", "Mads", Role.USER);
        annaAccount = account(11L, "anna@example.com", "annaholm88", Role.USER);
        annaAccount.markEmailVerified(LOCAL_NOW);
        annaAccount.linkToSpeaker(anna);
        admin = account(12L, "admin@example.com", "Admin", Role.ADMIN);

        when(videoRepository.findById(1L)).thenReturn(Optional.of(video));
        for (Account account : List.of(mads, annaAccount, admin)) {
            when(accountRepository.findWithSpeakerByEmail(account.getEmail())).thenReturn(Optional.of(account));
        }
        when(accountRepository.findBySpeaker(anna)).thenReturn(Optional.of(annaAccount));
        // Saving gives the comment an id, like the database
        when(commentRepository.save(any(Comment.class))).thenAnswer(invocation -> {
            Comment saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 100L);
            return saved;
        });
    }

    private static Account account(Long id, String email, String name, Role role) {
        Account account = new Account(email, name, "hash", role);
        ReflectionTestUtils.setField(account, "id", id);
        return account;
    }

    private Comment comment(Long id, Account author, String text, LocalDateTime createdAt) {
        Comment comment = new Comment(video, author, text, createdAt);
        ReflectionTestUtils.setField(comment, "id", id);
        return comment;
    }

    // --- Reading ---

    @Test
    void getComments_withoutAccess_isLocked_andReadsNoComments() {
        when(purchaseService.hasAccessToVideo("mads@example.com", 1L)).thenReturn(false);

        CommentSection section = service.getComments("mads@example.com", 1L);

        assertThat(section.isCanComment()).isFalse();
        assertThat(section.getComments()).isEmpty();
        verifyNoInteractions(commentRepository);
    }

    @Test
    void getComments_showsNameTimeAndWhatTheViewerMayDelete() {
        when(purchaseService.hasAccessToVideo("mads@example.com", 1L)).thenReturn(true);
        when(commentRepository.findByVideoIdOrderByCreatedAtDescIdDesc(1L)).thenReturn(List.of(
                comment(2L, annaAccount, "Tak fordi I kom!", LOCAL_NOW.minusHours(1)),
                comment(1L, mads, "God debat", LOCAL_NOW.minusDays(2))));

        CommentSection section = service.getComments("mads@example.com", 1L);

        assertThat(section.isCanComment()).isTrue();
        assertThat(section.getCountLabel()).isEqualTo("2 kommentarer");
        CommentView annaComment = section.getComments().get(0);
        // A verified speaker comments under the speaker's name, with the check mark and "Taler i videoen"
        assertThat(annaComment.getAuthorName()).isEqualTo("Anna Holm");
        assertThat(annaComment.isVerifiedSpeaker()).isTrue();
        assertThat(annaComment.isSpeakerInVideo()).isTrue();
        assertThat(annaComment.isDeletable()).isFalse();
        assertThat(annaComment.getTimeAgoLabel()).isEqualTo("for 1 time siden");

        CommentView madsComment = section.getComments().get(1);
        assertThat(madsComment.getAuthorName()).isEqualTo("Mads");
        assertThat(madsComment.isVerifiedSpeaker()).isFalse();
        assertThat(madsComment.isSpeakerInVideo()).isFalse();
        assertThat(madsComment.isDeletable()).isTrue();
    }

    @Test
    void getComments_adminMayDeleteEveryComment() {
        when(purchaseService.hasAccessToVideo("admin@example.com", 1L)).thenReturn(true);
        when(commentRepository.findByVideoIdOrderByCreatedAtDescIdDesc(1L)).thenReturn(List.of(
                comment(1L, mads, "God debat", LOCAL_NOW)));

        assertThat(service.getComments("admin@example.com", 1L).getComments().getFirst().isDeletable()).isTrue();
    }

    @Test
    void getComments_unknownVideo_throwsNotFound() {
        when(videoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getComments("mads@example.com", 99L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void verifiedSpeaker_inAnotherVideo_hasCheckMark_butNotTheSpeakerLabel() {
        Video other = new Video("Andet foredrag", null, 30, BigDecimal.TEN, null,
                new Event("Folkemødet 2025", BigDecimal.TEN, "Allinge", 2025), "ref-2");
        ReflectionTestUtils.setField(other, "id", 2L);
        when(videoRepository.findById(2L)).thenReturn(Optional.of(other));
        when(purchaseService.hasAccessToVideo("mads@example.com", 2L)).thenReturn(true);
        Comment comment = new Comment(other, annaAccount, "Hej", LOCAL_NOW);
        when(commentRepository.findByVideoIdOrderByCreatedAtDescIdDesc(2L)).thenReturn(List.of(comment));

        CommentView view = service.getComments("mads@example.com", 2L).getComments().getFirst();

        assertThat(view.isVerifiedSpeaker()).isTrue();
        assertThat(view.isSpeakerInVideo()).isFalse();
    }

    // --- Writing ---

    @Test
    void addComment_withAccess_savesTheComment_andNotifiesTheSpeaker() {
        when(purchaseService.hasAccessToVideo("mads@example.com", 1L)).thenReturn(true);

        service.addComment("mads@example.com", 1L, null, "  God debat  ");

        ArgumentCaptor<Comment> saved = ArgumentCaptor.forClass(Comment.class);
        verify(commentRepository).save(saved.capture());
        assertThat(saved.getValue().getText()).isEqualTo("God debat");
        assertThat(saved.getValue().getAccount()).isSameAs(mads);
        assertThat(saved.getValue().getVideo()).isSameAs(video);
        assertThat(saved.getValue().getCreatedAt()).isEqualTo(LOCAL_NOW);
        verify(notificationService).notify(annaAccount, "Ny kommentar på \"Klimadebat\"",
                "Mads skrev: God debat", "/videos/1/watch#comment-100");
    }

    @Test
    void addComment_bySpeakerOnOwnVideo_doesNotNotifyThemselves() {
        when(purchaseService.hasAccessToVideo("anna@example.com", 1L)).thenReturn(true);

        service.addComment("anna@example.com", 1L, null, "Tak!");

        verify(commentRepository).save(any(Comment.class));
        verifyNoInteractions(notificationService);
    }

    @Test
    void addComment_longComment_isShortenedInTheNotification() {
        when(purchaseService.hasAccessToVideo("mads@example.com", 1L)).thenReturn(true);

        service.addComment("mads@example.com", 1L, null, "a".repeat(500));

        ArgumentCaptor<String> message = ArgumentCaptor.forClass(String.class);
        verify(notificationService).notify(eq(annaAccount), anyString(), message.capture(), anyString());
        assertThat(message.getValue()).hasSize("Mads skrev: ".length() + 120).endsWith("...");
    }

    @Test
    void addComment_withoutAccess_isDenied_andSavesNothing() {
        when(purchaseService.hasAccessToVideo("mads@example.com", 1L)).thenReturn(false);

        assertThatThrownBy(() -> service.addComment("mads@example.com", 1L, null, "Hej"))
                .isInstanceOf(AccessDeniedException.class);
        verify(commentRepository, never()).save(any());
        verifyNoInteractions(notificationService);
    }

    @Test
    void addComment_blankText_isRejected() {
        when(purchaseService.hasAccessToVideo("mads@example.com", 1L)).thenReturn(true);

        assertThatThrownBy(() -> service.addComment("mads@example.com", 1L, null, "  "))
                .isInstanceOf(IllegalArgumentException.class);
        verify(commentRepository, never()).save(any());
    }

    // --- Deleting ---

    @Test
    void deleteComment_byAuthor_deletesIt_andReturnsTheVideo() {
        Comment comment = comment(5L, mads, "God debat", LOCAL_NOW);
        Comment reply = Comment.reply(comment, annaAccount, "Tak", LOCAL_NOW);
        ReflectionTestUtils.setField(reply, "id", 6L);
        when(commentRepository.findWithAccountAndVideoById(5L)).thenReturn(Optional.of(comment));
        when(commentRepository.findByParentId(5L)).thenReturn(List.of(reply));

        assertThat(service.deleteComment("mads@example.com", 5L)).isEqualTo(1L);
        // The replies, and the likes and reports on all of them, go too
        verify(likeRepository).deleteByCommentIdIn(List.of(5L, 6L));
        verify(reportRepository).deleteByCommentIdIn(List.of(5L, 6L));
        verify(commentRepository).deleteAll(List.of(reply));
        verify(commentRepository).delete(comment);
    }

    @Test
    void deleteComment_byAdmin_deletesSomeoneElsesComment() {
        Comment comment = comment(5L, mads, "God debat", LOCAL_NOW);
        when(commentRepository.findWithAccountAndVideoById(5L)).thenReturn(Optional.of(comment));

        service.deleteComment("admin@example.com", 5L);

        verify(commentRepository).delete(comment);
    }

    @Test
    void deleteComment_bySomeoneElse_isDenied() {
        Comment comment = comment(5L, mads, "God debat", LOCAL_NOW);
        when(commentRepository.findWithAccountAndVideoById(5L)).thenReturn(Optional.of(comment));

        assertThatThrownBy(() -> service.deleteComment("anna@example.com", 5L))
                .isInstanceOf(AccessDeniedException.class);
        verify(commentRepository, never()).delete(any());
    }

    @Test
    void deleteComment_unknown_throwsNotFound() {
        when(commentRepository.findWithAccountAndVideoById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.deleteComment("mads@example.com", 99L)).isInstanceOf(NotFoundException.class);
    }

    // --- Replies ---

    @Test
    void reply_isSavedUnderTheComment_andNotifiesItsAuthorAndTheSpeaker() {
        Comment parent = comment(5L, admin, "Hvad synes I?", LOCAL_NOW.minusHours(2));
        when(commentRepository.findWithAccountAndVideoById(5L)).thenReturn(Optional.of(parent));
        when(purchaseService.hasAccessToVideo("mads@example.com", 1L)).thenReturn(true);

        assertThat(service.addComment("mads@example.com", 1L, 5L, "Enig!")).isEqualTo(100L);

        ArgumentCaptor<Comment> saved = ArgumentCaptor.forClass(Comment.class);
        verify(commentRepository).save(saved.capture());
        assertThat(saved.getValue().getParent()).isSameAs(parent);
        verify(notificationService).notify(admin, "Mads svarede på din kommentar", "Mads skrev: Enig!",
                "/videos/1/watch#comment-100");
        verify(notificationService).notify(eq(annaAccount), eq("Ny kommentar på \"Klimadebat\""), anyString(), anyString());
    }

    @Test
    void replyToAReply_goesUnderTheTopLevelComment() {
        Comment top = comment(5L, admin, "Hvad synes I?", LOCAL_NOW.minusHours(2));
        Comment reply = Comment.reply(top, mads, "Enig", LOCAL_NOW.minusHours(1));
        ReflectionTestUtils.setField(reply, "id", 6L);
        when(commentRepository.findWithAccountAndVideoById(6L)).thenReturn(Optional.of(reply));
        when(purchaseService.hasAccessToVideo("anna@example.com", 1L)).thenReturn(true);

        service.addComment("anna@example.com", 1L, 6L, "Tak begge to");

        ArgumentCaptor<Comment> saved = ArgumentCaptor.forClass(Comment.class);
        verify(commentRepository).save(saved.capture());
        assertThat(saved.getValue().getParent()).isSameAs(top);
        // Mads, who was replied to, is told; Anna (the author and speaker) is not
        verify(notificationService).notify(eq(mads), eq("Anna Holm svarede på din kommentar"), anyString(), anyString());
        verify(notificationService, never()).notify(eq(annaAccount), anyString(), anyString(), anyString());
    }

    @Test
    void replyToTheSpeaker_givesTheSpeakerOnlyOneNotification() {
        Comment parent = comment(5L, annaAccount, "Spørg løs", LOCAL_NOW.minusHours(2));
        when(commentRepository.findWithAccountAndVideoById(5L)).thenReturn(Optional.of(parent));
        when(purchaseService.hasAccessToVideo("mads@example.com", 1L)).thenReturn(true);

        service.addComment("mads@example.com", 1L, 5L, "Hvad med Bornholm?");

        verify(notificationService, times(1)).notify(eq(annaAccount), anyString(), anyString(), anyString());
        verify(notificationService).notify(eq(annaAccount), eq("Mads svarede på din kommentar"), anyString(), anyString());
    }

    @Test
    void reply_toACommentUnderAnotherVideo_isNotFound() {
        Video other = new Video("Andet", null, 30, BigDecimal.TEN, null,
                new Event("Folkemødet 2025", BigDecimal.TEN, "Allinge", 2025), "ref-2");
        ReflectionTestUtils.setField(other, "id", 2L);
        Comment elsewhere = new Comment(other, admin, "Hej", LOCAL_NOW);
        ReflectionTestUtils.setField(elsewhere, "id", 9L);
        when(commentRepository.findWithAccountAndVideoById(9L)).thenReturn(Optional.of(elsewhere));
        when(purchaseService.hasAccessToVideo("mads@example.com", 1L)).thenReturn(true);

        assertThatThrownBy(() -> service.addComment("mads@example.com", 1L, 9L, "Svar"))
                .isInstanceOf(NotFoundException.class);
        verify(commentRepository, never()).save(any());
    }

    @Test
    void getComments_putsRepliesUnderTheirComment_oldestFirst_andCountsThem() {
        Comment top = comment(5L, admin, "Hvad synes I?", LOCAL_NOW.minusHours(3));
        Comment first = Comment.reply(top, mads, "Første svar", LOCAL_NOW.minusHours(2));
        ReflectionTestUtils.setField(first, "id", 6L);
        Comment second = Comment.reply(top, annaAccount, "Andet svar", LOCAL_NOW.minusHours(1));
        ReflectionTestUtils.setField(second, "id", 7L);
        when(purchaseService.hasAccessToVideo("mads@example.com", 1L)).thenReturn(true);
        // The repository gives newest first
        when(commentRepository.findByVideoIdOrderByCreatedAtDescIdDesc(1L)).thenReturn(List.of(second, first, top));

        CommentSection section = service.getComments("mads@example.com", 1L);

        assertThat(section.getComments()).extracting(CommentView::getId).containsExactly(5L);
        assertThat(section.getComments().getFirst().getReplies()).extracting(CommentView::getText)
                .containsExactly("Første svar", "Andet svar");
        assertThat(section.getComments().getFirst().getReplyCountLabel()).isEqualTo("2 svar");
        assertThat(section.getCountLabel()).isEqualTo("3 kommentarer");
    }

    // --- Likes ---

    @Test
    void getComments_showsLikeCounts_andWhatTheViewerLikes_andHasReported() {
        Comment annaComment = comment(5L, annaAccount, "Tak!", LOCAL_NOW);
        Comment adminComment = comment(4L, admin, "Velkommen", LOCAL_NOW.minusHours(1));
        Comment madsComment = comment(3L, mads, "God debat", LOCAL_NOW.minusHours(2));
        when(purchaseService.hasAccessToVideo("mads@example.com", 1L)).thenReturn(true);
        when(commentRepository.findByVideoIdOrderByCreatedAtDescIdDesc(1L))
                .thenReturn(List.of(annaComment, adminComment, madsComment));
        when(likeRepository.findByCommentVideoId(1L)).thenReturn(List.of(
                new CommentLike(annaComment, mads, LOCAL_NOW), new CommentLike(annaComment, admin, LOCAL_NOW),
                new CommentLike(adminComment, annaAccount, LOCAL_NOW)));
        when(reportRepository.findByAccountIdAndCommentVideoId(10L, 1L)).thenReturn(List.of(
                new CommentReport(adminComment, mads, ReportReason.SPAM, LOCAL_NOW)));

        List<CommentView> views = service.getComments("mads@example.com", 1L).getComments();

        assertThat(views).extracting(CommentView::getLikeCount).containsExactly(2, 1, 0);
        assertThat(views).extracting(CommentView::isLikedByViewer).containsExactly(true, false, false);
        // Mads may report the others' comments, has already reported the admin's, and cannot report his own
        assertThat(views).extracting(CommentView::isReportable).containsExactly(true, true, false);
        assertThat(views).extracting(CommentView::isReportedByViewer).containsExactly(false, true, false);
    }

    @Test
    void toggleLike_likes_andLikingAgainRemovesTheLike() {
        Comment comment = comment(5L, annaAccount, "Tak!", LOCAL_NOW);
        when(commentRepository.findWithAccountAndVideoById(5L)).thenReturn(Optional.of(comment));
        when(purchaseService.hasAccessToVideo("mads@example.com", 1L)).thenReturn(true);
        when(likeRepository.findByCommentIdAndAccountId(5L, 10L)).thenReturn(Optional.empty());

        assertThat(service.toggleLike("mads@example.com", 5L)).isEqualTo(1L);
        ArgumentCaptor<CommentLike> like = ArgumentCaptor.forClass(CommentLike.class);
        verify(likeRepository).save(like.capture());
        assertThat(like.getValue().getAccount()).isSameAs(mads);
        assertThat(like.getValue().getComment()).isSameAs(comment);

        CommentLike existing = new CommentLike(comment, mads, LOCAL_NOW);
        when(likeRepository.findByCommentIdAndAccountId(5L, 10L)).thenReturn(Optional.of(existing));
        service.toggleLike("mads@example.com", 5L);
        verify(likeRepository).delete(existing);
    }

    @Test
    void toggleLike_withoutAccess_isDenied() {
        when(commentRepository.findWithAccountAndVideoById(5L))
                .thenReturn(Optional.of(comment(5L, annaAccount, "Tak!", LOCAL_NOW)));
        when(purchaseService.hasAccessToVideo("mads@example.com", 1L)).thenReturn(false);

        assertThatThrownBy(() -> service.toggleLike("mads@example.com", 5L)).isInstanceOf(AccessDeniedException.class);
        verify(likeRepository, never()).save(any());
    }

    // --- Reports ---

    @Test
    void reportComment_savesTheReportWithTheReason_onlyOnce() {
        Comment comment = comment(5L, annaAccount, "Køb billige ure", LOCAL_NOW);
        when(commentRepository.findWithAccountAndVideoById(5L)).thenReturn(Optional.of(comment));
        when(purchaseService.hasAccessToVideo("mads@example.com", 1L)).thenReturn(true);

        assertThat(service.reportComment("mads@example.com", 5L, ReportReason.SPAM)).isEqualTo(1L);
        ArgumentCaptor<CommentReport> report = ArgumentCaptor.forClass(CommentReport.class);
        verify(reportRepository).save(report.capture());
        assertThat(report.getValue().getReason()).isEqualTo(ReportReason.SPAM);
        assertThat(report.getValue().getAccount()).isSameAs(mads);

        // Reporting again changes nothing
        when(reportRepository.existsByCommentIdAndAccountId(5L, 10L)).thenReturn(true);
        service.reportComment("mads@example.com", 5L, ReportReason.HATE);
        verify(reportRepository, times(1)).save(any());
    }

    @Test
    void reportComment_ownComment_isRejected() {
        when(commentRepository.findWithAccountAndVideoById(5L))
                .thenReturn(Optional.of(comment(5L, mads, "God debat", LOCAL_NOW)));
        when(purchaseService.hasAccessToVideo("mads@example.com", 1L)).thenReturn(true);

        assertThatThrownBy(() -> service.reportComment("mads@example.com", 5L, ReportReason.SPAM))
                .isInstanceOf(IllegalArgumentException.class);
        verify(reportRepository, never()).save(any());
    }

    @Test
    void reportComment_withoutAccess_isDenied() {
        when(commentRepository.findWithAccountAndVideoById(5L))
                .thenReturn(Optional.of(comment(5L, annaAccount, "Tak!", LOCAL_NOW)));
        when(purchaseService.hasAccessToVideo("mads@example.com", 1L)).thenReturn(false);

        assertThatThrownBy(() -> service.reportComment("mads@example.com", 5L, ReportReason.SPAM))
                .isInstanceOf(AccessDeniedException.class);
    }

    // --- Admin ---

    @Test
    void getReportedComments_groupsReportsPerComment_mostReportedFirst_withReasons() {
        Comment spam = comment(5L, mads, "Køb billige ure", LOCAL_NOW.minusDays(1));
        Comment rude = comment(6L, annaAccount, "Dumt", LOCAL_NOW.minusDays(1));
        when(reportRepository.findAllByOrderByCreatedAtAsc()).thenReturn(List.of(
                new CommentReport(rude, mads, ReportReason.HATE, LOCAL_NOW.minusHours(5)),
                new CommentReport(spam, annaAccount, ReportReason.SPAM, LOCAL_NOW.minusHours(4)),
                new CommentReport(spam, admin, ReportReason.SPAM, LOCAL_NOW.minusHours(3)),
                new CommentReport(spam, account(13L, "per@example.com", "Per", Role.USER), ReportReason.OTHER,
                        LOCAL_NOW.minusHours(1))));

        List<ReportedComment> reported = service.getReportedComments();

        assertThat(reported).extracting(ReportedComment::getCommentId).containsExactly(5L, 6L);
        ReportedComment first = reported.getFirst();
        assertThat(first.getReportCount()).isEqualTo(3);
        assertThat(first.getReasons()).containsExactly("Spam eller reklame (2)", "Andet (1)");
        assertThat(first.getAuthorEmail()).isEqualTo("mads@example.com");
        assertThat(first.getVideoTitle()).isEqualTo("Klimadebat");
        assertThat(first.getLastReportedLabel()).isEqualTo("for 1 time siden");
        assertThat(reported.get(1).getAuthorName()).isEqualTo("Anna Holm");
    }

    @Test
    void dismissReports_removesOnlyTheReports() {
        service.dismissReports(5L);

        verify(reportRepository).deleteByCommentIdIn(List.of(5L));
        verify(commentRepository, never()).delete(any());
    }

    @Test
    void deleteReportedComment_deletesTheComment() {
        Comment comment = comment(5L, mads, "Køb billige ure", LOCAL_NOW);
        when(commentRepository.findWithAccountAndVideoById(5L)).thenReturn(Optional.of(comment));

        service.deleteReportedComment(5L);

        verify(reportRepository).deleteByCommentIdIn(List.of(5L));
        verify(commentRepository).delete(comment);
    }
}
