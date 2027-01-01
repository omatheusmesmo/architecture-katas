package dev.omatheusmesmo.katas.agiledt.beta.domain;

import java.util.UUID;

public interface BetaDistributionPort {

    void recordChapterPublished(UUID bookId, UUID chapterId, int versionNumber);
}
