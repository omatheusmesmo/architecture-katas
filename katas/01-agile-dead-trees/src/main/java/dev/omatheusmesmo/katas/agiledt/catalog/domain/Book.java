package dev.omatheusmesmo.katas.agiledt.catalog.domain;

import java.util.Objects;
import java.util.UUID;

public final class Book {

    private final UUID id;
    private final String title;
    private final String authorName;
    private final long priceCents;
    private final boolean betaEnabled;

    private Book(UUID id, String title, String authorName, long priceCents, boolean betaEnabled) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.title = requireNonBlank(title, "title must not be blank");
        this.authorName = requireNonBlank(authorName, "authorName must not be blank");
        if (priceCents < 1) {
            throw new IllegalArgumentException("priceCents must be >= 1");
        }
        this.priceCents = priceCents;
        this.betaEnabled = betaEnabled;
    }

    public static Book create(String title, String authorName, long priceCents, boolean betaEnabled) {
        return new Book(UUID.randomUUID(), title, authorName, priceCents, betaEnabled);
    }

    public static Book reconstitute(UUID id, String title, String authorName, long priceCents, boolean betaEnabled) {
        return new Book(id, title, authorName, priceCents, betaEnabled);
    }

    public UUID getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthorName() {
        return authorName;
    }

    public long getPriceCents() {
        return priceCents;
    }

    public boolean isBetaEnabled() {
        return betaEnabled;
    }

    private static String requireNonBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }
}
