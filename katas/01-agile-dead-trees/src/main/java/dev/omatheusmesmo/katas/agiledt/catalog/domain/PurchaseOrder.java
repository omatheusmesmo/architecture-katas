package dev.omatheusmesmo.katas.agiledt.catalog.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class PurchaseOrder {

    private final UUID id;
    private final UUID bookId;
    private final String customerId;
    private final BookFormat format;
    private final long amountCents;
    private final Instant createdAt;

    private PurchaseOrder(
            UUID id,
            UUID bookId,
            String customerId,
            BookFormat format,
            long amountCents,
            Instant createdAt
    ) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.bookId = Objects.requireNonNull(bookId, "bookId must not be null");
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("customerId must not be blank");
        }
        this.customerId = customerId;
        this.format = Objects.requireNonNull(format, "format must not be null");
        if (amountCents < 1) {
            throw new IllegalArgumentException("amountCents must be >= 1");
        }
        this.amountCents = amountCents;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
    }

    public static PurchaseOrder place(Book book, String customerId, BookFormat format, Instant createdAt) {
        Objects.requireNonNull(book, "book must not be null");
        Objects.requireNonNull(format, "format must not be null");
        if (format == BookFormat.BETA && !book.isBetaEnabled()) {
            throw new IllegalStateException("Book " + book.getId() + " does not offer a BETA edition");
        }
        return new PurchaseOrder(
                UUID.randomUUID(),
                book.getId(),
                customerId,
                format,
                book.getPriceCents(),
                createdAt
        );
    }

    public static PurchaseOrder reconstitute(
            UUID id,
            UUID bookId,
            String customerId,
            BookFormat format,
            long amountCents,
            Instant createdAt
    ) {
        return new PurchaseOrder(id, bookId, customerId, format, amountCents, createdAt);
    }

    public UUID getId() {
        return id;
    }

    public UUID getBookId() {
        return bookId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public BookFormat getFormat() {
        return format;
    }

    public long getAmountCents() {
        return amountCents;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
