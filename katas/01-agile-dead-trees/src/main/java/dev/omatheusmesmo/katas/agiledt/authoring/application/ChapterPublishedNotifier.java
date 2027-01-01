package dev.omatheusmesmo.katas.agiledt.authoring.application;

import dev.omatheusmesmo.katas.agiledt.authoring.domain.ChapterPublishedEvent;

public interface ChapterPublishedNotifier {

    void onBetaChapterPublished(ChapterPublishedEvent event);
}
