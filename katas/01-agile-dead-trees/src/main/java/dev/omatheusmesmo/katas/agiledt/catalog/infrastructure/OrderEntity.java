package dev.omatheusmesmo.katas.agiledt.catalog.infrastructure;

import dev.omatheusmesmo.katas.agiledt.catalog.domain.BookFormat;
import dev.omatheusmesmo.katas.agiledt.catalog.domain.PurchaseOrder;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(schema = "catalog", name = "orders")
class OrderEntity {

    @Id
    UUID id;

    @Column(name = "book_id", nullable = false)
    UUID bookId;

    @Column(name = "customer_id", nullable = false, length = 128)
    String customerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    BookFormat format;

    @Column(name = "amount_cents", nullable = false)
    long amountCents;

    @Column(name = "created_at", nullable = false)
    Instant createdAt;

    static OrderEntity fromDomain(PurchaseOrder order) {
        OrderEntity entity = new OrderEntity();
        entity.id = order.getId();
        entity.bookId = order.getBookId();
        entity.customerId = order.getCustomerId();
        entity.format = order.getFormat();
        entity.amountCents = order.getAmountCents();
        entity.createdAt = order.getCreatedAt();
        return entity;
    }

    PurchaseOrder toDomain() {
        return PurchaseOrder.reconstitute(id, bookId, customerId, format, amountCents, createdAt);
    }
}
