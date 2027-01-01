package dev.omatheusmesmo.katas.agiledt.authoring.infrastructure;

import dev.omatheusmesmo.katas.agiledt.authoring.domain.ChapterStatus;
import dev.omatheusmesmo.katas.agiledt.authoring.domain.ChapterVersion;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(schema = "authoring", name = "chapter_snapshots")
class ChapterSnapshotEntity {

    @Id
    UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "chapter_id", nullable = false)
    ChapterEntity chapter;

    @Column(name = "version_number", nullable = false)
    int versionNumber;

    @Column(nullable = false, length = 255)
    String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    String content;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    ChapterStatus status;

    @Column(name = "published_at", nullable = false)
    Instant publishedAt;

    static ChapterSnapshotEntity fromDomain(ChapterEntity parent, ChapterVersion version) {
        ChapterSnapshotEntity entity = new ChapterSnapshotEntity();
        entity.id = UUID.randomUUID();
        entity.chapter = parent;
        entity.versionNumber = version.versionNumber();
        entity.title = version.title();
        entity.content = version.content();
        entity.status = version.status();
        entity.publishedAt = version.publishedAt();
        return entity;
    }

    ChapterVersion toDomain() {
        return new ChapterVersion(versionNumber, title, content, status, publishedAt);
    }
}
