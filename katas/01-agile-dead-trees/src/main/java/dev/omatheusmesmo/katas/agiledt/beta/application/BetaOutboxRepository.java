package dev.omatheusmesmo.katas.agiledt.beta.application;

import dev.omatheusmesmo.katas.agiledt.beta.domain.BetaOutboxEvent;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface BetaOutboxRepository {

    void enqueue(BetaOutboxEvent event);

    List<BetaOutboxEvent> findPending();

    List<BetaOutboxEvent> findByChapterId(UUID chapterId);

    void markDispatched(UUID eventId, Instant dispatchedAt);
}
