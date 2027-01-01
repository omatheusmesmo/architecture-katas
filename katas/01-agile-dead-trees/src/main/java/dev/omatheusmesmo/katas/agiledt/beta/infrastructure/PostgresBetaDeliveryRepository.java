package dev.omatheusmesmo.katas.agiledt.beta.infrastructure;

import dev.omatheusmesmo.katas.agiledt.beta.application.BetaDeliveryRepository;
import dev.omatheusmesmo.katas.agiledt.beta.domain.BetaDelivery;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class PostgresBetaDeliveryRepository implements BetaDeliveryRepository {

    private final EntityManager entityManager;

    @Inject
    public PostgresBetaDeliveryRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    @Transactional
    public boolean recordDeliveryIfAbsent(BetaDelivery delivery) {
        int inserted = entityManager.createNativeQuery(
                        "INSERT INTO beta.deliveries (event_id, subscriber_id, book_id, chapter_id, version_number, delivered_at) " +
                                "VALUES (:eventId, :subscriberId, :bookId, :chapterId, :versionNumber, :deliveredAt) " +
                                "ON CONFLICT (event_id, subscriber_id) DO NOTHING"
                )
                .setParameter("eventId", delivery.eventId())
                .setParameter("subscriberId", delivery.subscriberId())
                .setParameter("bookId", delivery.bookId())
                .setParameter("chapterId", delivery.chapterId())
                .setParameter("versionNumber", delivery.versionNumber())
                .setParameter("deliveredAt", delivery.deliveredAt())
                .executeUpdate();
        return inserted > 0;
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<BetaDelivery> findBySubscriber(String subscriberId) {
        List<Object[]> rows = entityManager.createNativeQuery(
                        "SELECT event_id, subscriber_id, book_id, chapter_id, version_number, delivered_at " +
                                "FROM beta.deliveries WHERE subscriber_id = :subscriberId ORDER BY delivered_at ASC"
                )
                .setParameter("subscriberId", subscriberId)
                .getResultList();
        return rows.stream()
                .map(row -> new BetaDelivery(
                        (UUID) row[0],
                        (String) row[1],
                        (UUID) row[2],
                        (UUID) row[3],
                        ((Number) row[4]).intValue(),
                        toInstant(row[5])
                ))
                .toList();
    }

    private static Instant toInstant(Object value) {
        if (value instanceof Instant instant) {
            return instant;
        }
        if (value instanceof OffsetDateTime offsetDateTime) {
            return offsetDateTime.toInstant();
        }
        if (value instanceof Timestamp timestamp) {
            return timestamp.toInstant();
        }
        throw new IllegalStateException("Unexpected timestamp type: " + value.getClass());
    }
}
