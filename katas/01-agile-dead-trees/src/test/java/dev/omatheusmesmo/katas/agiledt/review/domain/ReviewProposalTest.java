package dev.omatheusmesmo.katas.agiledt.review.domain;

import dev.omatheusmesmo.katas.agiledt.authoring.domain.Chapter;
import dev.omatheusmesmo.katas.agiledt.authoring.domain.ChapterStatus;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReviewProposalTest {

    @Test
    void acceptingTechnicalReviewProposalUpdatesChapterAndIncrementsVersion() {
        Chapter chapter = Chapter.draft(UUID.randomUUID(), 1, "Architecture", "Initial body");
        chapter.submitForTechnicalReview();

        ReviewProposal proposal = ReviewProposal.propose(
                chapter,
                ReviewStage.TECHNICAL_REVIEW,
                "reviewer-1",
                "Clarify bounded contexts",
                "Software Architecture",
                "Updated body with bounded contexts"
        );

        assertEquals(ProposalStatus.OPEN, proposal.getStatus());
        assertEquals(ReviewStage.TECHNICAL_REVIEW, proposal.getStage());

        proposal.accept(chapter);

        assertEquals(ProposalStatus.ACCEPTED, proposal.getStatus());
        assertEquals(ChapterStatus.IN_TECH_REVIEW, chapter.getStatus());
        assertEquals("Software Architecture", chapter.getTitle());
        assertEquals("Updated body with bounded contexts", chapter.getContent());
        assertEquals(2, chapter.getVersionNumber());
    }

    @Test
    void rejectingCopyEditProposalLeavesChapterUnchanged() {
        Chapter chapter = Chapter.draft(UUID.randomUUID(), 1, "Copy", "Original copy");
        chapter.submitForTechnicalReview();
        chapter.approveTechnicalReview();

        ReviewProposal proposal = ReviewProposal.propose(
                chapter,
                ReviewStage.COPY_EDIT,
                "copy-editor-1",
                "Tighten phrasing",
                "Tighter Copy",
                "Edited copy"
        );

        proposal.reject();

        assertEquals(ProposalStatus.REJECTED, proposal.getStatus());
        assertEquals("Copy", chapter.getTitle());
        assertEquals("Original copy", chapter.getContent());
        assertEquals(1, chapter.getVersionNumber());
    }

    @Test
    void rejectsOpeningProposalWhenChapterIsInWrongStage() {
        Chapter chapter = Chapter.draft(UUID.randomUUID(), 1, "Ch", "Body");

        assertThrows(IllegalStateException.class, () -> ReviewProposal.propose(
                chapter, ReviewStage.TECHNICAL_REVIEW, "r1", "comment", "Ch", "New body"));
        assertThrows(IllegalStateException.class, () -> ReviewProposal.propose(
                chapter, ReviewStage.COPY_EDIT, "r1", "comment", "Ch", "New body"));

        chapter.submitForTechnicalReview();
        assertThrows(IllegalStateException.class, () -> ReviewProposal.propose(
                chapter, ReviewStage.COPY_EDIT, "r1", "comment", "Ch", "New body"));

        chapter.approveTechnicalReview();
        assertThrows(IllegalStateException.class, () -> ReviewProposal.propose(
                chapter, ReviewStage.TECHNICAL_REVIEW, "r1", "comment", "Ch", "New body"));
    }

    @Test
    void rejectsResolvingAlreadyResolvedProposal() {
        Chapter chapter = Chapter.draft(UUID.randomUUID(), 1, "Ch", "Body");
        chapter.submitForTechnicalReview();

        ReviewProposal accepted = ReviewProposal.propose(
                chapter, ReviewStage.TECHNICAL_REVIEW, "r1", "fix", "Ch 2", "Body 2");
        accepted.accept(chapter);
        assertThrows(IllegalStateException.class, () -> accepted.accept(chapter));
        assertThrows(IllegalStateException.class, accepted::reject);

        ReviewProposal rejected = ReviewProposal.propose(
                chapter, ReviewStage.TECHNICAL_REVIEW, "r2", "fix", "Ch 3", "Body 3");
        rejected.reject();
        assertThrows(IllegalStateException.class, rejected::reject);
        assertThrows(IllegalStateException.class, () -> rejected.accept(chapter));
    }
}
