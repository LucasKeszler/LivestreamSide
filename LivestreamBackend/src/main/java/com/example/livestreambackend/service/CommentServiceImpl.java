package com.example.livestreambackend.service;

import com.example.livestreambackend.dto.CommentSection;
import com.example.livestreambackend.dto.CommentView;
import com.example.livestreambackend.dto.ReportedComment;
import com.example.livestreambackend.dto.TimeAgo;
import com.example.livestreambackend.exception.NotFoundException;
import com.example.livestreambackend.model.Account;
import com.example.livestreambackend.model.Comment;
import com.example.livestreambackend.model.CommentLike;
import com.example.livestreambackend.model.CommentReport;
import com.example.livestreambackend.model.ReportReason;
import com.example.livestreambackend.model.Role;
import com.example.livestreambackend.model.Speaker;
import com.example.livestreambackend.model.Video;
import com.example.livestreambackend.repository.AccountRepository;
import com.example.livestreambackend.repository.CommentLikeRepository;
import com.example.livestreambackend.repository.CommentReportRepository;
import com.example.livestreambackend.repository.CommentRepository;
import com.example.livestreambackend.repository.VideoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final CommentLikeRepository likeRepository;
    private final CommentReportRepository reportRepository;
    private final VideoRepository videoRepository;
    private final AccountRepository accountRepository;
    private final PurchaseService purchaseService;
    private final NotificationService notificationService;
    private final Clock clock;

    @Autowired
    public CommentServiceImpl(CommentRepository commentRepository, CommentLikeRepository likeRepository,
                              CommentReportRepository reportRepository, VideoRepository videoRepository,
                              AccountRepository accountRepository, PurchaseService purchaseService,
                              NotificationService notificationService) {
        this(commentRepository, likeRepository, reportRepository, videoRepository, accountRepository,
                purchaseService, notificationService, Clock.systemDefaultZone());
    }

    /**
     * For tests, so the time can be controlled.
     */
    CommentServiceImpl(CommentRepository commentRepository, CommentLikeRepository likeRepository,
                       CommentReportRepository reportRepository, VideoRepository videoRepository,
                       AccountRepository accountRepository, PurchaseService purchaseService,
                       NotificationService notificationService, Clock clock) {
        this.commentRepository = commentRepository;
        this.likeRepository = likeRepository;
        this.reportRepository = reportRepository;
        this.videoRepository = videoRepository;
        this.accountRepository = accountRepository;
        this.purchaseService = purchaseService;
        this.notificationService = notificationService;
        this.clock = clock;
    }

    // ---------- Reading ----------

    @Override
    @Transactional(readOnly = true)
    public CommentSection getComments(String email, Long videoId) {
        Video video = findVideo(videoId);
        if (!purchaseService.hasAccessToVideo(email, videoId)) {
            return CommentSection.locked(videoId);
        }
        Account viewer = findAccount(email);
        ViewContext context = new ViewContext(viewer, video, LocalDateTime.now(clock),
                likeRepository.findByCommentVideoId(videoId),
                reportRepository.findByAccountIdAndCommentVideoId(viewer.getId(), videoId));

        // One query for all comments under the video; the replies are put under their comment here
        List<Comment> all = commentRepository.findByVideoIdOrderByCreatedAtDescIdDesc(videoId);
        Map<Long, List<Comment>> repliesByParent = new HashMap<>();
        for (Comment comment : all) {
            if (comment.isReply()) {
                repliesByParent.computeIfAbsent(comment.getParent().getId(), id -> new ArrayList<>()).add(comment);
            }
        }

        List<CommentView> comments = all.stream()
                .filter(comment -> !comment.isReply())
                .map(comment -> {
                    // Replies oldest first, so a conversation reads from the top, like YouTube
                    List<CommentView> replies = repliesByParent.getOrDefault(comment.getId(), List.of()).stream()
                            .sorted(Comparator.comparing(Comment::getCreatedAt).thenComparing(Comment::getId,
                                    Comparator.nullsLast(Comparator.naturalOrder())))
                            .map(reply -> toView(reply, context, List.of()))
                            .toList();
                    return toView(comment, context, replies);
                })
                .toList();
        return new CommentSection(videoId, true, comments);
    }

    // ---------- Writing ----------

    @Override
    @Transactional
    public Long addComment(String email, Long videoId, Long parentId, String text) {
        Video video = findVideo(videoId);
        requireAccess(email, videoId, "Du skal have adgang til videoen for at kommentere");
        Account author = findAccount(email);
        LocalDateTime now = LocalDateTime.now(clock);

        Comment comment;
        Comment parent = null;
        if (parentId == null) {
            comment = new Comment(video, author, text, now);
        } else {
            parent = findComment(parentId);
            // The comment replied to must be under the same video
            if (!parent.getVideo().getId().equals(videoId)) {
                throw new NotFoundException("Kommentaren findes ikke");
            }
            comment = Comment.reply(parent, author, text, now);
        }
        Comment saved = commentRepository.save(comment);
        notifyAboutNewComment(video, author, saved, parent);
        return saved.getId();
    }

    @Override
    @Transactional
    public Long deleteComment(String email, Long commentId) {
        Comment comment = findComment(commentId);
        Account account = findAccount(email);
        if (!comment.isWrittenBy(account) && account.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Du kan kun slette dine egne kommentarer");
        }
        Long videoId = comment.getVideo().getId();
        deleteWithReplies(comment);
        return videoId;
    }

    @Override
    @Transactional
    public Long toggleLike(String email, Long commentId) {
        Comment comment = findComment(commentId);
        Long videoId = comment.getVideo().getId();
        requireAccess(email, videoId, "Du skal have adgang til videoen for at synes godt om kommentarer");
        Account account = findAccount(email);

        likeRepository.findByCommentIdAndAccountId(commentId, account.getId())
                .ifPresentOrElse(likeRepository::delete,
                        () -> likeRepository.save(new CommentLike(comment, account, LocalDateTime.now(clock))));
        return videoId;
    }

    @Override
    @Transactional
    public Long reportComment(String email, Long commentId, ReportReason reason) {
        Comment comment = findComment(commentId);
        Long videoId = comment.getVideo().getId();
        requireAccess(email, videoId, "Du skal have adgang til videoen for at rapportere kommentarer");
        Account account = findAccount(email);
        if (comment.isWrittenBy(account)) {
            throw new IllegalArgumentException("Du kan ikke rapportere din egen kommentar");
        }
        // Reporting twice changes nothing (and the database only allows one report per user and comment)
        if (!reportRepository.existsByCommentIdAndAccountId(commentId, account.getId())) {
            reportRepository.save(new CommentReport(comment, account, reason, LocalDateTime.now(clock)));
        }
        return videoId;
    }

    // ---------- Admin ----------

    @Override
    @Transactional(readOnly = true)
    public List<ReportedComment> getReportedComments() {
        LocalDateTime now = LocalDateTime.now(clock);
        // Group the reports per comment, keeping the order of the first report
        Map<Long, List<CommentReport>> byComment = new LinkedHashMap<>();
        for (CommentReport report : reportRepository.findAllByOrderByCreatedAtAsc()) {
            byComment.computeIfAbsent(report.getComment().getId(), id -> new ArrayList<>()).add(report);
        }

        return byComment.values().stream()
                .map(reports -> toReportedComment(reports, now))
                // The most reported first; otherwise the oldest report first
                .sorted(Comparator.comparingInt(ReportedComment::getReportCount).reversed())
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long countReportedComments() {
        return reportRepository.countReportedComments();
    }

    @Override
    @Transactional
    public void dismissReports(Long commentId) {
        reportRepository.deleteByCommentIdIn(List.of(commentId));
    }

    @Override
    @Transactional
    public void deleteReportedComment(Long commentId) {
        deleteWithReplies(findComment(commentId));
    }

    // ---------- Helpers ----------

    /**
     * Deletes the comment, its replies and their likes and reports (first the rows that point to the comments).
     */
    private void deleteWithReplies(Comment comment) {
        List<Comment> replies = comment.isReply() ? List.of() : commentRepository.findByParentId(comment.getId());
        List<Long> ids = new ArrayList<>();
        ids.add(comment.getId());
        replies.forEach(reply -> ids.add(reply.getId()));

        likeRepository.deleteByCommentIdIn(ids);
        reportRepository.deleteByCommentIdIn(ids);
        commentRepository.deleteAll(replies);
        commentRepository.delete(comment);
    }

    /**
     * Tells the speakers in the video (who have an account) about the new comment, like YouTube tells the creator,
     * and tells the author of the comment that is replied to. Nobody is told about their own comment, and nobody
     * gets two notifications about the same comment.
     */
    private void notifyAboutNewComment(Video video, Account author, Comment comment, Comment parent) {
        String link = "/videos/" + video.getId() + "/watch#comment-" + comment.getId();
        String message = displayName(author) + " skrev: " + shorten(comment.getText(), 120);
        Set<Long> notified = new java.util.HashSet<>();
        notified.add(author.getId());

        if (parent != null) {
            // The reply goes under the top-level comment, but the one replied to is told
            Account parentAuthor = parent.getAccount();
            if (notified.add(parentAuthor.getId())) {
                notificationService.notify(parentAuthor, shorten(displayName(author) + " svarede på din kommentar", 150),
                        message, link);
            }
        }
        for (Speaker speaker : video.getSpeakers()) {
            accountRepository.findBySpeaker(speaker)
                    .filter(account -> notified.add(account.getId()))
                    .ifPresent(account -> notificationService.notify(account,
                            shorten("Ny kommentar på \"" + video.getTitle() + "\"", 150), message, link));
        }
    }

    private CommentView toView(Comment comment, ViewContext context, List<CommentView> replies) {
        Account author = comment.getAccount();
        Speaker speaker = author.getSpeaker();
        boolean own = comment.isWrittenBy(context.viewer());
        return new CommentView(comment.getId(), displayName(author), author.isVerifiedSpeaker(),
                speaker != null && context.speakerIds().contains(speaker.getId()),
                comment.getText(), TimeAgo.label(comment.getCreatedAt(), context.now()),
                context.admin() || own,
                context.likeCounts().getOrDefault(comment.getId(), 0L).intValue(),
                context.likedIds().contains(comment.getId()),
                !own, context.reportedIds().contains(comment.getId()),
                replies);
    }

    private ReportedComment toReportedComment(List<CommentReport> reports, LocalDateTime now) {
        Comment comment = reports.getFirst().getComment();
        Map<ReportReason, Long> counts = reports.stream()
                .collect(Collectors.groupingBy(CommentReport::getReason, () -> new java.util.EnumMap<>(ReportReason.class),
                        Collectors.counting()));
        List<String> reasons = counts.entrySet().stream()
                .sorted(Map.Entry.<ReportReason, Long>comparingByValue().reversed())
                .map(entry -> entry.getKey().getLabel() + " (" + entry.getValue() + ")")
                .toList();
        LocalDateTime lastReported = reports.getLast().getCreatedAt();
        return new ReportedComment(comment.getId(), comment.getVideo().getId(), comment.getVideo().getTitle(),
                displayName(comment.getAccount()), comment.getAccount().getEmail(), comment.getText(),
                comment.isReply(), TimeAgo.label(comment.getCreatedAt(), now), reports.size(), reasons,
                TimeAgo.label(lastReported, now));
    }

    /**
     * A verified speaker comments under the speaker's name (the verified identity); others under the account's name.
     */
    private String displayName(Account account) {
        return account.isVerifiedSpeaker() ? account.getSpeaker().getName() : account.getName();
    }

    /**
     * The text cut to at most max characters, with "..." at the end if it was cut.
     */
    private String shorten(String text, int max) {
        return text.length() <= max ? text : text.substring(0, max - 3) + "...";
    }

    private void requireAccess(String email, Long videoId, String message) {
        if (!purchaseService.hasAccessToVideo(email, videoId)) {
            throw new AccessDeniedException(message);
        }
    }

    private Video findVideo(Long videoId) {
        return videoRepository.findById(videoId)
                .orElseThrow(() -> new NotFoundException("Videoen findes ikke"));
    }

    private Comment findComment(Long commentId) {
        return commentRepository.findWithAccountAndVideoById(commentId)
                .orElseThrow(() -> new NotFoundException("Kommentaren findes ikke"));
    }

    private Account findAccount(String email) {
        return accountRepository.findWithSpeakerByEmail(Account.normalizeEmail(email))
                .orElseThrow(() -> new NotFoundException("Kontoen findes ikke"));
    }

    /**
     * What is the same for every comment on the page: the viewer, the video's speakers, likes and the viewer's reports.
     */
    private record ViewContext(Account viewer, boolean admin, Set<Long> speakerIds, LocalDateTime now,
                               Map<Long, Long> likeCounts, Set<Long> likedIds, Set<Long> reportedIds) {

        ViewContext(Account viewer, Video video, LocalDateTime now, List<CommentLike> likes,
                    List<CommentReport> ownReports) {
            this(viewer, viewer.getRole() == Role.ADMIN,
                    video.getSpeakers().stream().map(Speaker::getId).filter(Objects::nonNull).collect(Collectors.toSet()),
                    now,
                    likes.stream().collect(Collectors.groupingBy(like -> like.getComment().getId(), Collectors.counting())),
                    likes.stream().filter(like -> like.getAccount().getId().equals(viewer.getId()))
                            .map(like -> like.getComment().getId()).collect(Collectors.toSet()),
                    ownReports.stream().map(report -> report.getComment().getId()).collect(Collectors.toSet()));
        }
    }
}
