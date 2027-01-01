package dev.omatheusmesmo.katas.agiledt.beta.infrastructure;

import dev.omatheusmesmo.katas.agiledt.beta.application.BetaSubscriptionPort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class PostgresBetaSubscriptionRepository implements BetaSubscriptionPort {

    private final EntityManager entityManager;

    @Inject
    public PostgresBetaSubscriptionRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    @Transactional
    public void subscribe(UUID bookId, String customerId) {
        entityManager.createNativeQuery(
                        "INSERT INTO beta.subscribers (book_id, customer_id, subscribed_at) " +
                                "VALUES (:bookId, :customerId, :subscribedAt) " +
                                "ON CONFLICT (book_id, customer_id) DO NOTHING"
                )
                .setParameter("bookId", bookId)
                .setParameter("customerId", customerId)
                .setParameter("subscribedAt", Instant.now())
                .executeUpdate();
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<String> findSubscribers(UUID bookId) {
        return entityManager.createNativeQuery(
                        "SELECT customer_id FROM beta.subscribers WHERE book_id = :bookId ORDER BY subscribed_at ASC"
                )
                .setParameter("bookId", bookId)
                .getResultList();
    }
}
