package dev.omatheusmesmo.katas.agiledt.review.domain;

import dev.omatheusmesmo.katas.agiledt.authoring.domain.Chapter;
import dev.omatheusmesmo.katas.agiledt.authoring.domain.ChapterStatus;

import java.util.Objects;
import java.util.UUID;

public final class ReviewProposal {

    private final UUID id;
    private final UUID chapterId;
    private final ReviewStage stage;
    private final String reviewerId;
    private final String comment;
    private final String proposedTitle;
    private final String proposedContent;
    private ProposalStatus status;

    private ReviewProposal(
            UUID id,
            UUID chapterId,
            ReviewStage stage,
            String reviewerId,
            String comment,
            String proposedTitle,
            String proposedContent
    ) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.chapterId = Objects.requireNonNull(chapterId, "chapterId must not be null");
        this.stage = Objects.requireNonNull(stage, "stage must not be null");
        this.reviewerId = requireNonBlank(reviewerId, "reviewerId must not be blank");
        this.comment = requireNonBlank(comment, "comment must not be blank");
        this.proposedTitle = requireNonBlank(proposedTitle, "proposedTitle must not be blank");
        this.proposedContent = requireNonBlank(proposedContent, "proposedContent must not be blank");
        this.status = ProposalStatus.OPEN;
    }

    public static ReviewProposal propose(
            Chapter chapter,
            ReviewStage stage,
            String reviewerId,
            String comment,
            String proposedTitle,
            String proposedContent
    ) {
        Objects.requireNonNull(chapter, "chapter must not be null");
        Objects.requireNonNull(stage, "stage must not be null");
        ChapterStatus expected = expectedChapterStatus(stage);
        if (chapter.getStatus() != expected) {
            throw new IllegalStateException(
                    "Cannot open " + stage + " proposal when chapter is in status " + chapter.getStatus()
            );
        }
        return new ReviewProposal(
                UUID.randomUUID(),
                chapter.getId(),
                stage,
                reviewerId,
                comment,
                proposedTitle,
                proposedContent
        );
    }

    public void accept(Chapter chapter) {
        Objects.requireNonNull(chapter, "chapter must not be null");
        ensureOpen();
        if (!chapter.getId().equals(chapterId)) {
            throw new IllegalArgumentException("Proposal does not belong to chapter " + chapter.getId());
        }
        ChapterStatus expected = expectedChapterStatus(stage);
        if (chapter.getStatus() != expected) {
            throw new IllegalStateException(
                    "Cannot accept " + stage + " proposal when chapter is in status " + chapter.getStatus()
            );
        }
        chapter.applyAcceptedRevision(proposedTitle, proposedContent);
        this.status = ProposalStatus.ACCEPTED;
    }

    public void reject() {
        ensureOpen();
        this.status = ProposalStatus.REJECTED;
    }

    public UUID getId() {
        return id;
    }

    public UUID getChapterId() {
        return chapterId;
    }

    public ReviewStage getStage() {
        return stage;
    }

    public String getReviewerId() {
        return reviewerId;
    }

    public String getComment() {
        return comment;
    }

    public String getProposedTitle() {
        return proposedTitle;
    }

    public String getProposedContent() {
        return proposedContent;
    }

    public ProposalStatus getStatus() {
        return status;
    }

    private void ensureOpen() {
        if (status != ProposalStatus.OPEN) {
            throw new IllegalStateException("Proposal is already resolved with status " + status);
        }
    }

    private static ChapterStatus expectedChapterStatus(ReviewStage stage) {
        return switch (stage) {
            case TECHNICAL_REVIEW -> ChapterStatus.IN_TECH_REVIEW;
            case COPY_EDIT -> ChapterStatus.IN_COPY_EDIT;
        };
    }

    private static String requireNonBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }
}
