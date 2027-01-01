package dev.omatheusmesmo.katas.agiledt.authoring.application;

import dev.omatheusmesmo.katas.agiledt.authoring.domain.Chapter;
import dev.omatheusmesmo.katas.agiledt.authoring.domain.ChapterPublishedEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

@ApplicationScoped
public class AuthoringService {

    private final ChapterRepository chapterRepository;
    private final ChapterPublishedNotifier chapterPublishedNotifier;
    private final Clock clock;

    @Inject
    public AuthoringService(
            ChapterRepository chapterRepository,
            ChapterPublishedNotifier chapterPublishedNotifier
    ) {
        this(chapterRepository, chapterPublishedNotifier, Clock.systemUTC());
    }

    public AuthoringService(
            ChapterRepository chapterRepository,
            ChapterPublishedNotifier chapterPublishedNotifier,
            Clock clock
    ) {
        this.chapterRepository = chapterRepository;
        this.chapterPublishedNotifier = chapterPublishedNotifier;
        this.clock = clock;
    }

    @Transactional
    public Chapter createDraft(UUID bookId, int chapterNumber, String title, String content) {
        Chapter chapter = Chapter.draft(bookId, chapterNumber, title, content);
        return chapterRepository.save(chapter);
    }

    public Chapter getChapter(UUID bookId, UUID chapterId) {
        return chapterRepository.findById(chapterId)
                .filter(chapter -> chapter.getBookId().equals(bookId))
                .orElseThrow(() -> new ChapterNotFoundException(bookId, chapterId));
    }

    @Transactional
    public Chapter submitForTechnicalReview(UUID bookId, UUID chapterId) {
        Chapter chapter = getChapter(bookId, chapterId);
        chapter.submitForTechnicalReview();
        return chapterRepository.save(chapter);
    }

    @Transactional
    public Chapter approveTechnicalReview(UUID bookId, UUID chapterId) {
        Chapter chapter = getChapter(bookId, chapterId);
        chapter.approveTechnicalReview();
        return chapterRepository.save(chapter);
    }

    @Transactional
    public Chapter publishBeta(UUID bookId, UUID chapterId) {
        Chapter chapter = getChapter(bookId, chapterId);
        Instant publishedAt = clock.instant();
        chapter.publishBeta(publishedAt);
        Chapter saved = chapterRepository.save(chapter);
        chapterPublishedNotifier.onBetaChapterPublished(new ChapterPublishedEvent(
                UUID.randomUUID(),
                saved.getBookId(),
                saved.getId(),
                saved.getVersionNumber(),
                saved.getTitle(),
                publishedAt
        ));
        return saved;
    }
}
