package dev.omatheusmesmo.katas.agiledt.catalog.infrastructure;

import dev.omatheusmesmo.katas.agiledt.catalog.application.OrderRepository;
import dev.omatheusmesmo.katas.agiledt.catalog.domain.PurchaseOrder;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class PostgresOrderRepository implements OrderRepository {

    private final EntityManager entityManager;

    @Inject
    public PostgresOrderRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    @Transactional
    public PurchaseOrder save(PurchaseOrder order) {
        OrderEntity entity = OrderEntity.fromDomain(order);
        entityManager.persist(entity);
        entityManager.flush();
        return entity.toDomain();
    }
}
