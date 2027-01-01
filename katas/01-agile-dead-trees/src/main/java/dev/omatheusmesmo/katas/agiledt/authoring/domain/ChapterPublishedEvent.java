package dev.omatheusmesmo.katas.agiledt.authoring.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record ChapterPublishedEvent(
        UUID eventId,
        UUID bookId,
        UUID chapterId,
        int versionNumber,
        String title,
        Instant publishedAt
) {
    public ChapterPublishedEvent {
        Objects.requireNonNull(eventId, "eventId must not be null");
        Objects.requireNonNull(bookId, "bookId must not be null");
        Objects.requireNonNull(chapterId, "chapterId must not be null");
        if (versionNumber < 1) {
            throw new IllegalArgumentException("versionNumber must be >= 1");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title must not be blank");
        }
        Objects.requireNonNull(publishedAt, "publishedAt must not be null");
    }
}
