package dev.omatheusmesmo.katas.agiledt.authoring.domain;

import java.time.Instant;
import java.util.Objects;

public record ChapterVersion(
        int versionNumber,
        String title,
        String content,
        ChapterStatus status,
        Instant publishedAt
) {
    public ChapterVersion {
        if (versionNumber < 1) {
            throw new IllegalArgumentException("versionNumber must be >= 1");
        }
        Objects.requireNonNull(title, "title must not be null");
        Objects.requireNonNull(content, "content must not be null");
        Objects.requireNonNull(status, "status must not be null");
        Objects.requireNonNull(publishedAt, "publishedAt must not be null");
    }
}
