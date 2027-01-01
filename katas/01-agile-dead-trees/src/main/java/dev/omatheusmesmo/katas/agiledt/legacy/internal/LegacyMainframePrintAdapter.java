package dev.omatheusmesmo.katas.agiledt.legacy.internal;

import dev.omatheusmesmo.katas.agiledt.catalog.domain.PrintOrderPort;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Deterministic stub adapter isolating the legacy printing mainframe behind the ACL.
 */
@ApplicationScoped
public class LegacyMainframePrintAdapter implements PrintOrderPort {

    private final List<String> payloads = new CopyOnWriteArrayList<>();

    @Override
    public void submitPrintOrder(UUID bookId, int copies) {
        if (bookId == null || copies < 1) {
            throw new IllegalArgumentException("bookId must not be null and copies must be >= 1");
        }
        payloads.add("PRT|" + bookId + "|" + String.format("%04d", copies));
    }

    public List<String> recordedPayloads() {
        return List.copyOf(payloads);
    }

    public void clear() {
        payloads.clear();
    }
}
