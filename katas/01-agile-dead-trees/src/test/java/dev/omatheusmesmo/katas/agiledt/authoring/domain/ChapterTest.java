package dev.omatheusmesmo.katas.agiledt.authoring.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChapterTest {

    private static final Instant T1 = Instant.parse("2027-01-01T12:00:00Z");
    private static final Instant T2 = Instant.parse("2027-01-02T12:00:00Z");
    private static final Instant T3 = Instant.parse("2027-01-03T12:00:00Z");

    @Test
    void draftCreationStartsInDraftWithVersionOne() {
        UUID bookId = UUID.randomUUID();

        Chapter chapter = Chapter.draft(bookId, 1, "Intro", "Initial content");

        assertNotNull(chapter.getId());
        assertEquals(bookId, chapter.getBookId());
        assertEquals(1, chapter.getChapterNumber());
        assertEquals("Intro", chapter.getTitle());
        assertEquals("Initial content", chapter.getContent());
        assertEquals(ChapterStatus.DRAFT, chapter.getStatus());
        assertEquals(1, chapter.getVersionNumber());
        assertTrue(chapter.getPublishedSnapshots().isEmpty());
    }

    @Test
    void draftCreationValidatesRequiredFields() {
        UUID bookId = UUID.randomUUID();

        assertThrows(IllegalArgumentException.class, () -> Chapter.draft(null, 1, "Intro", "Content"));
        assertThrows(IllegalArgumentException.class, () -> Chapter.draft(bookId, 0, "Intro", "Content"));
        assertThrows(IllegalArgumentException.class, () -> Chapter.draft(bookId, 1, "   ", "Content"));
        assertThrows(IllegalArgumentException.class, () -> Chapter.draft(bookId, 1, "Intro", ""));
    }

    @Test
    void happyPathTransitionsThroughBetaAndFinalRecordingSnapshots() {
        Chapter chapter = Chapter.draft(UUID.randomUUID(), 1, "Modularity", "Draft text");

        chapter.submitForTechnicalReview();
        assertEquals(ChapterStatus.IN_TECH_REVIEW, chapter.getStatus());

        chapter.approveTechnicalReview();
        assertEquals(ChapterStatus.IN_COPY_EDIT, chapter.getStatus());

        chapter.publishBeta(T1);
        assertEquals(ChapterStatus.PUBLISHED_BETA, chapter.getStatus());
        assertEquals(1, chapter.getPublishedSnapshots().size());
        ChapterVersion betaSnapshot = chapter.getPublishedSnapshots().getFirst();
        assertEquals(1, betaSnapshot.versionNumber());
        assertEquals(ChapterStatus.PUBLISHED_BETA, betaSnapshot.status());
        assertEquals(T1, betaSnapshot.publishedAt());

        chapter.publishFinal(T2);
        assertEquals(ChapterStatus.PUBLISHED_FINAL, chapter.getStatus());
        assertEquals(2, chapter.getPublishedSnapshots().size());
        ChapterVersion finalSnapshot = chapter.getPublishedSnapshots().getLast();
        assertEquals(1, finalSnapshot.versionNumber());
        assertEquals(ChapterStatus.PUBLISHED_FINAL, finalSnapshot.status());
        assertEquals(T2, finalSnapshot.publishedAt());
    }

    @Test
    void betaRevisionLoopPreservesImmutablePreviousSnapshot() {
        Chapter chapter = Chapter.draft(UUID.randomUUID(), 2, "Outbox", "First beta");
        chapter.submitForTechnicalReview();
        chapter.approveTechnicalReview();
        chapter.publishBeta(T1);

        chapter.reopenForRevision();
        assertEquals(ChapterStatus.DRAFT, chapter.getStatus());
        assertEquals(2, chapter.getVersionNumber());

        chapter.updateDraft("Outbox Pattern", "Updated beta");
        chapter.submitForTechnicalReview();
        chapter.approveTechnicalReview();
        chapter.publishBeta(T3);

        assertEquals(2, chapter.getPublishedSnapshots().size());
        ChapterVersion first = chapter.getPublishedSnapshots().get(0);
        ChapterVersion second = chapter.getPublishedSnapshots().get(1);
        assertEquals("Outbox", first.title());
        assertEquals("First beta", first.content());
        assertEquals(1, first.versionNumber());
        assertEquals("Outbox Pattern", second.title());
        assertEquals("Updated beta", second.content());
        assertEquals(2, second.versionNumber());
    }

    @Test
    void reviewRevisionRequestReturnsToDraftAndIncrementsVersion() {
        Chapter techChapter = Chapter.draft(UUID.randomUUID(), 1, "Ch 1", "v1");
        techChapter.submitForTechnicalReview();
        techChapter.requestRevision();
        assertEquals(ChapterStatus.DRAFT, techChapter.getStatus());
        assertEquals(2, techChapter.getVersionNumber());

        Chapter copyChapter = Chapter.draft(UUID.randomUUID(), 2, "Ch 2", "v1");
        copyChapter.submitForTechnicalReview();
        copyChapter.approveTechnicalReview();
        copyChapter.requestRevision();
        assertEquals(ChapterStatus.DRAFT, copyChapter.getStatus());
        assertEquals(2, copyChapter.getVersionNumber());
    }

    @Test
    void invalidTransitionsThrowIllegalChapterTransitionException() {
        Chapter draft = Chapter.draft(UUID.randomUUID(), 1, "Ch 1", "v1");
        assertThrows(IllegalChapterTransitionException.class, () -> draft.publishBeta(T1));
        assertThrows(IllegalChapterTransitionException.class, () -> draft.publishFinal(T1));
        assertThrows(IllegalChapterTransitionException.class, draft::approveTechnicalReview);
        assertThrows(IllegalChapterTransitionException.class, draft::requestRevision);
        assertThrows(IllegalChapterTransitionException.class, draft::reopenForRevision);

        draft.submitForTechnicalReview();
        assertThrows(IllegalChapterTransitionException.class, () -> draft.updateDraft("New", "Text"));
        assertThrows(IllegalChapterTransitionException.class, () -> draft.publishBeta(T1));
        assertThrows(IllegalChapterTransitionException.class, () -> draft.publishFinal(T1));

        draft.approveTechnicalReview();
        draft.publishFinal(T1);
        assertThrows(IllegalChapterTransitionException.class, () -> draft.updateDraft("Late", "Edit"));
        assertThrows(IllegalChapterTransitionException.class, draft::submitForTechnicalReview);
        assertThrows(IllegalChapterTransitionException.class, draft::approveTechnicalReview);
        assertThrows(IllegalChapterTransitionException.class, draft::requestRevision);
        assertThrows(IllegalChapterTransitionException.class, () -> draft.publishBeta(T2));
        assertThrows(IllegalChapterTransitionException.class, draft::reopenForRevision);
        assertThrows(IllegalChapterTransitionException.class, () -> draft.publishFinal(T2));
    }
}
