package dev.omatheusmesmo.katas.agiledt.beta.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record BetaOutboxEvent(
        UUID id,
        UUID bookId,
        UUID chapterId,
        int versionNumber,
        String title,
        OutboxEventStatus status,
        Instant createdAt,
        Instant dispatchedAt
) {
    public BetaOutboxEvent {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(bookId, "bookId must not be null");
        Objects.requireNonNull(chapterId, "chapterId must not be null");
        if (versionNumber < 1) {
            throw new IllegalArgumentException("versionNumber must be >= 1");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title must not be blank");
        }
        Objects.requireNonNull(status, "status must not be null");
        Objects.requireNonNull(createdAt, "createdAt must not be null");
    }
}
