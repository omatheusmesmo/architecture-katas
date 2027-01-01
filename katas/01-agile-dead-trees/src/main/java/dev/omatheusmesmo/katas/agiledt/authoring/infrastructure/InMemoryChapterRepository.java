package dev.omatheusmesmo.katas.agiledt.authoring.infrastructure;

import dev.omatheusmesmo.katas.agiledt.authoring.application.ChapterRepository;
import dev.omatheusmesmo.katas.agiledt.authoring.domain.Chapter;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@ApplicationScoped
public class InMemoryChapterRepository implements ChapterRepository {

    private final Map<UUID, Chapter> store = new ConcurrentHashMap<>();

    @Override
    public Chapter save(Chapter chapter) {
        store.put(chapter.getId(), chapter);
        return chapter;
    }

    @Override
    public Optional<Chapter> findById(UUID id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Chapter> findByBookId(UUID bookId) {
        return store.values().stream()
                .filter(chapter -> chapter.getBookId().equals(bookId))
                .toList();
    }
}
