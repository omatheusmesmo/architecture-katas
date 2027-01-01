package dev.omatheusmesmo.katas.agiledt.beta.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record BetaDelivery(
        UUID eventId,
        String subscriberId,
        UUID bookId,
        UUID chapterId,
        int versionNumber,
        Instant deliveredAt
) {
    public BetaDelivery {
        Objects.requireNonNull(eventId, "eventId must not be null");
        if (subscriberId == null || subscriberId.isBlank()) {
            throw new IllegalArgumentException("subscriberId must not be blank");
        }
        Objects.requireNonNull(bookId, "bookId must not be null");
        Objects.requireNonNull(chapterId, "chapterId must not be null");
        if (versionNumber < 1) {
            throw new IllegalArgumentException("versionNumber must be >= 1");
        }
        Objects.requireNonNull(deliveredAt, "deliveredAt must not be null");
    }
}
