package dev.omatheusmesmo.katas.agiledt.legacy.internal;

import dev.omatheusmesmo.katas.agiledt.catalog.domain.PrintOrderPort;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.UUID;

/**
 * Deterministic stub adapter isolating the legacy printing mainframe behind the ACL.
 */
@ApplicationScoped
public class LegacyMainframePrintAdapter implements PrintOrderPort {

    @Override
    public void submitPrintOrder(UUID bookId, int copies) {
        if (bookId == null || copies < 1) {
            throw new IllegalArgumentException("bookId must not be null and copies must be >= 1");
        }
    }
}
