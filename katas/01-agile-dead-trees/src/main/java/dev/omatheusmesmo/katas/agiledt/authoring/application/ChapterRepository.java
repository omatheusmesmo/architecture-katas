package dev.omatheusmesmo.katas.agiledt.authoring.application;

import dev.omatheusmesmo.katas.agiledt.authoring.domain.Chapter;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChapterRepository {

    Chapter save(Chapter chapter);

    Optional<Chapter> findById(UUID id);

    List<Chapter> findByBookId(UUID bookId);
}
