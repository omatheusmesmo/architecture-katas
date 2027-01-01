package dev.omatheusmesmo.katas.agiledt.authoring.infrastructure;

import dev.omatheusmesmo.katas.agiledt.authoring.application.ChapterRepository;
import dev.omatheusmesmo.katas.agiledt.authoring.domain.Chapter;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class PostgresChapterRepository implements ChapterRepository {

    private final EntityManager entityManager;

    @Inject
    public PostgresChapterRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    @Transactional
    public Chapter save(Chapter chapter) {
        ChapterEntity existing = entityManager.find(ChapterEntity.class, chapter.getId());
        if (existing == null) {
            ChapterEntity entity = ChapterEntity.fromDomain(chapter);
            entityManager.persist(entity);
            entityManager.flush();
            return entity.toDomain();
        }
        existing.updateFromDomain(chapter);
        entityManager.flush();
        return existing.toDomain();
    }

    @Override
    public Optional<Chapter> findById(UUID id) {
        return Optional.ofNullable(entityManager.find(ChapterEntity.class, id))
                .map(ChapterEntity::toDomain);
    }

    @Override
    public List<Chapter> findByBookId(UUID bookId) {
        return entityManager.createQuery(
                        "SELECT c FROM ChapterEntity c WHERE c.bookId = :bookId ORDER BY c.chapterNumber ASC",
                        ChapterEntity.class
                )
                .setParameter("bookId", bookId)
                .getResultList()
                .stream()
                .map(ChapterEntity::toDomain)
                .toList();
    }
}
