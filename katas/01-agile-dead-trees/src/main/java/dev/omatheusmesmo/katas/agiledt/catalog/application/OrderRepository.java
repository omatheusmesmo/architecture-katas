package dev.omatheusmesmo.katas.agiledt.catalog.application;

import dev.omatheusmesmo.katas.agiledt.catalog.domain.PurchaseOrder;

public interface OrderRepository {

    PurchaseOrder save(PurchaseOrder order);
}
