package dev.omatheusmesmo.katas.agiledt.beta.infrastructure;

import dev.omatheusmesmo.katas.agiledt.beta.application.BetaOutboxRepository;
import dev.omatheusmesmo.katas.agiledt.beta.domain.BetaOutboxEvent;
import dev.omatheusmesmo.katas.agiledt.beta.domain.OutboxEventStatus;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class PostgresBetaOutboxRepository implements BetaOutboxRepository {

    private final EntityManager entityManager;

    @Inject
    public PostgresBetaOutboxRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    @Transactional
    public void enqueue(BetaOutboxEvent event) {
        entityManager.persist(BetaOutboxEntity.fromDomain(event));
    }

    @Override
    public List<BetaOutboxEvent> findPending() {
        return entityManager.createQuery(
                        "SELECT e FROM BetaOutboxEntity e WHERE e.status = :status ORDER BY e.createdAt ASC",
                        BetaOutboxEntity.class
                )
                .setParameter("status", OutboxEventStatus.PENDING)
                .getResultList()
                .stream()
                .map(BetaOutboxEntity::toDomain)
                .toList();
    }

    @Override
    public List<BetaOutboxEvent> findByChapterId(UUID chapterId) {
        return entityManager.createQuery(
                        "SELECT e FROM BetaOutboxEntity e WHERE e.chapterId = :chapterId ORDER BY e.createdAt ASC",
                        BetaOutboxEntity.class
                )
                .setParameter("chapterId", chapterId)
                .getResultList()
                .stream()
                .map(BetaOutboxEntity::toDomain)
                .toList();
    }

    @Override
    @Transactional
    public void markDispatched(UUID eventId, Instant dispatchedAt) {
        BetaOutboxEntity entity = entityManager.find(BetaOutboxEntity.class, eventId);
        if (entity != null) {
            entity.status = OutboxEventStatus.DISPATCHED;
            entity.dispatchedAt = dispatchedAt;
        }
    }
}
