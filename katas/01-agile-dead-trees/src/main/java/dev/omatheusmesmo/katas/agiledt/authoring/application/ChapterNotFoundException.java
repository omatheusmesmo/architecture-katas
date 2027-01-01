package dev.omatheusmesmo.katas.agiledt.authoring.application;

import java.util.UUID;

public class ChapterNotFoundException extends RuntimeException {

    public ChapterNotFoundException(UUID bookId, UUID chapterId) {
        super("Chapter " + chapterId + " not found for book " + bookId);
    }
}
