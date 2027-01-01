package dev.omatheusmesmo.katas.agiledt.legacy.internal;

import dev.omatheusmesmo.katas.agiledt.catalog.domain.BookFormat;
import dev.omatheusmesmo.katas.agiledt.catalog.domain.RoyaltyReportingPort;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Deterministic stub adapter isolating legacy Excel/CSV royalty reporting behind the ACL.
 */
@ApplicationScoped
public class LegacyExcelRoyaltyAdapter implements RoyaltyReportingPort {

    private static final double ROYALTY_RATE = 0.15;

    private final List<String> rows = new CopyOnWriteArrayList<>();

    @Override
    public void reportSale(UUID bookId, BookFormat format, long amountCents) {
        Objects.requireNonNull(bookId, "bookId must not be null");
        Objects.requireNonNull(format, "format must not be null");
        if (amountCents < 1) {
            throw new IllegalArgumentException("amountCents must be >= 1");
        }
        long royaltyCents = Math.round(amountCents * ROYALTY_RATE);
        rows.add(bookId + "," + format + "," + amountCents + "," + royaltyCents);
    }

    public List<String> recordedRows() {
        return List.copyOf(rows);
    }

    public void clear() {
        rows.clear();
    }
}
