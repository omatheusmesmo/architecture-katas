package dev.omatheusmesmo.katas.agiledt.authoring.infrastructure;

import dev.omatheusmesmo.katas.agiledt.authoring.domain.Chapter;
import dev.omatheusmesmo.katas.agiledt.authoring.domain.ChapterStatus;
import dev.omatheusmesmo.katas.agiledt.authoring.domain.ChapterVersion;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(schema = "authoring", name = "chapters")
class ChapterEntity {

    @Id
    UUID id;

    @Column(name = "book_id", nullable = false)
    UUID bookId;

    @Column(name = "chapter_number", nullable = false)
    int chapterNumber;

    @Column(nullable = false, length = 255)
    String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    String content;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    ChapterStatus status;

    @Column(name = "version_number", nullable = false)
    int versionNumber;

    @OneToMany(mappedBy = "chapter", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("publishedAt ASC")
    List<ChapterSnapshotEntity> snapshots = new ArrayList<>();

    static ChapterEntity fromDomain(Chapter chapter) {
        ChapterEntity entity = new ChapterEntity();
        entity.id = chapter.getId();
        entity.updateFromDomain(chapter);
        return entity;
    }

    void updateFromDomain(Chapter chapter) {
        this.bookId = chapter.getBookId();
        this.chapterNumber = chapter.getChapterNumber();
        this.title = chapter.getTitle();
        this.content = chapter.getContent();
        this.status = chapter.getStatus();
        this.versionNumber = chapter.getVersionNumber();

        List<ChapterVersion> domainSnapshots = chapter.getPublishedSnapshots();
        for (int i = this.snapshots.size(); i < domainSnapshots.size(); i++) {
            this.snapshots.add(ChapterSnapshotEntity.fromDomain(this, domainSnapshots.get(i)));
        }
    }

    Chapter toDomain() {
        List<ChapterVersion> domainSnapshots = snapshots.stream()
                .map(ChapterSnapshotEntity::toDomain)
                .toList();
        return Chapter.reconstitute(
                id,
                bookId,
                chapterNumber,
                title,
                content,
                status,
                versionNumber,
                domainSnapshots
        );
    }
}
