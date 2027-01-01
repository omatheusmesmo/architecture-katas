package dev.omatheusmesmo.katas.agiledt.authoring.domain;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class Chapter {

    private final UUID id;
    private final UUID bookId;
    private final int chapterNumber;
    private String title;
    private String content;
    private ChapterStatus status;
    private int versionNumber;
    private final List<ChapterVersion> publishedSnapshots = new ArrayList<>();

    private Chapter(UUID id, UUID bookId, int chapterNumber, String title, String content) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.bookId = requireNonNullArg(bookId, "bookId must not be null");
        if (chapterNumber < 1) {
            throw new IllegalArgumentException("chapterNumber must be >= 1");
        }
        this.chapterNumber = chapterNumber;
        this.title = requireNonBlank(title, "title must not be blank");
        this.content = requireNonBlank(content, "content must not be blank");
        this.status = ChapterStatus.DRAFT;
        this.versionNumber = 1;
    }

    public static Chapter draft(UUID bookId, int chapterNumber, String title, String content) {
        return new Chapter(UUID.randomUUID(), bookId, chapterNumber, title, content);
    }

    public static Chapter reconstitute(
            UUID id,
            UUID bookId,
            int chapterNumber,
            String title,
            String content,
            ChapterStatus status,
            int versionNumber,
            List<ChapterVersion> snapshots
    ) {
        Chapter chapter = new Chapter(id, bookId, chapterNumber, title, content);
        chapter.status = Objects.requireNonNull(status, "status must not be null");
        if (versionNumber < 1) {
            throw new IllegalArgumentException("versionNumber must be >= 1");
        }
        chapter.versionNumber = versionNumber;
        if (snapshots != null) {
            chapter.publishedSnapshots.addAll(snapshots);
        }
        return chapter;
    }

    public void updateDraft(String newTitle, String newContent) {
        if (status != ChapterStatus.DRAFT) {
            throw new IllegalChapterTransitionException(status, "draft content can only be updated in DRAFT status");
        }
        this.title = requireNonBlank(newTitle, "title must not be blank");
        this.content = requireNonBlank(newContent, "content must not be blank");
    }

    public void applyAcceptedRevision(String newTitle, String newContent) {
        if (status != ChapterStatus.IN_TECH_REVIEW && status != ChapterStatus.IN_COPY_EDIT) {
            throw new IllegalChapterTransitionException(status, "review revisions can only be applied during review");
        }
        this.title = requireNonBlank(newTitle, "title must not be blank");
        this.content = requireNonBlank(newContent, "content must not be blank");
        this.versionNumber++;
    }

    public void submitForTechnicalReview() {
        requireStatus(ChapterStatus.DRAFT, ChapterStatus.IN_TECH_REVIEW);
        this.status = ChapterStatus.IN_TECH_REVIEW;
    }

    public void approveTechnicalReview() {
        requireStatus(ChapterStatus.IN_TECH_REVIEW, ChapterStatus.IN_COPY_EDIT);
        this.status = ChapterStatus.IN_COPY_EDIT;
    }

    public void requestRevision() {
        if (status != ChapterStatus.IN_TECH_REVIEW && status != ChapterStatus.IN_COPY_EDIT) {
            throw new IllegalChapterTransitionException(status, ChapterStatus.DRAFT);
        }
        this.status = ChapterStatus.DRAFT;
        this.versionNumber++;
    }

    public void publishBeta(Instant publishedAt) {
        Objects.requireNonNull(publishedAt, "publishedAt must not be null");
        requireStatus(ChapterStatus.IN_COPY_EDIT, ChapterStatus.PUBLISHED_BETA);
        this.status = ChapterStatus.PUBLISHED_BETA;
        this.publishedSnapshots.add(new ChapterVersion(versionNumber, title, content, status, publishedAt));
    }

    public void reopenForRevision() {
        requireStatus(ChapterStatus.PUBLISHED_BETA, ChapterStatus.DRAFT);
        this.status = ChapterStatus.DRAFT;
        this.versionNumber++;
    }

    public void publishFinal(Instant publishedAt) {
        Objects.requireNonNull(publishedAt, "publishedAt must not be null");
        if (status != ChapterStatus.IN_COPY_EDIT && status != ChapterStatus.PUBLISHED_BETA) {
            throw new IllegalChapterTransitionException(status, ChapterStatus.PUBLISHED_FINAL);
        }
        this.status = ChapterStatus.PUBLISHED_FINAL;
        this.publishedSnapshots.add(new ChapterVersion(versionNumber, title, content, status, publishedAt));
    }

    public UUID getId() {
        return id;
    }

    public UUID getBookId() {
        return bookId;
    }

    public int getChapterNumber() {
        return chapterNumber;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public ChapterStatus getStatus() {
        return status;
    }

    public int getVersionNumber() {
        return versionNumber;
    }

    public List<ChapterVersion> getPublishedSnapshots() {
        return Collections.unmodifiableList(publishedSnapshots);
    }

    private void requireStatus(ChapterStatus expected, ChapterStatus target) {
        if (status != expected) {
            throw new IllegalChapterTransitionException(status, target);
        }
    }

    private static <T> T requireNonNullArg(T value, String message) {
        if (value == null) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }

    private static String requireNonBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }
}
