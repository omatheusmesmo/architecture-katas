package dev.omatheusmesmo.katas.agiledt.beta.infrastructure;

import dev.omatheusmesmo.katas.agiledt.beta.domain.BetaOutboxEvent;
import dev.omatheusmesmo.katas.agiledt.beta.domain.OutboxEventStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(schema = "beta", name = "outbox_events")
class BetaOutboxEntity {

    @Id
    UUID id;

    @Column(name = "book_id", nullable = false)
    UUID bookId;

    @Column(name = "chapter_id", nullable = false)
    UUID chapterId;

    @Column(name = "version_number", nullable = false)
    int versionNumber;

    @Column(nullable = false, length = 255)
    String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    OutboxEventStatus status;

    @Column(name = "created_at", nullable = false)
    Instant createdAt;

    @Column(name = "dispatched_at")
    Instant dispatchedAt;

    static BetaOutboxEntity fromDomain(BetaOutboxEvent event) {
        BetaOutboxEntity entity = new BetaOutboxEntity();
        entity.id = event.id();
        entity.bookId = event.bookId();
        entity.chapterId = event.chapterId();
        entity.versionNumber = event.versionNumber();
        entity.title = event.title();
        entity.status = event.status();
        entity.createdAt = event.createdAt();
        entity.dispatchedAt = event.dispatchedAt();
        return entity;
    }

    BetaOutboxEvent toDomain() {
        return new BetaOutboxEvent(id, bookId, chapterId, versionNumber, title, status, createdAt, dispatchedAt);
    }
}
