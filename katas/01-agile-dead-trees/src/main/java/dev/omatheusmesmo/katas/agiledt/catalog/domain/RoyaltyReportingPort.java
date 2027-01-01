package dev.omatheusmesmo.katas.agiledt.catalog.domain;

import java.util.UUID;

public interface RoyaltyReportingPort {

    void reportSale(UUID bookId, BookFormat format, long amountCents);
}
