package dev.omatheusmesmo.katas.agiledt.authoring.application;

import dev.omatheusmesmo.katas.agiledt.authoring.domain.Chapter;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.time.Clock;
import java.util.UUID;

@ApplicationScoped
public class AuthoringService {

    private final ChapterRepository chapterRepository;
    private final Clock clock;

    @Inject
    public AuthoringService(ChapterRepository chapterRepository) {
        this(chapterRepository, Clock.systemUTC());
    }

    public AuthoringService(ChapterRepository chapterRepository, Clock clock) {
        this.chapterRepository = chapterRepository;
        this.clock = clock;
    }

    public Chapter createDraft(UUID bookId, int chapterNumber, String title, String content) {
        Chapter chapter = Chapter.draft(bookId, chapterNumber, title, content);
        return chapterRepository.save(chapter);
    }

    public Chapter getChapter(UUID bookId, UUID chapterId) {
        return chapterRepository.findById(chapterId)
                .filter(chapter -> chapter.getBookId().equals(bookId))
                .orElseThrow(() -> new ChapterNotFoundException(bookId, chapterId));
    }

    public Chapter submitForTechnicalReview(UUID bookId, UUID chapterId) {
        Chapter chapter = getChapter(bookId, chapterId);
        chapter.submitForTechnicalReview();
        return chapterRepository.save(chapter);
    }

    public Chapter approveTechnicalReview(UUID bookId, UUID chapterId) {
        Chapter chapter = getChapter(bookId, chapterId);
        chapter.approveTechnicalReview();
        return chapterRepository.save(chapter);
    }

    public Chapter publishBeta(UUID bookId, UUID chapterId) {
        Chapter chapter = getChapter(bookId, chapterId);
        chapter.publishBeta(clock.instant());
        return chapterRepository.save(chapter);
    }
}
