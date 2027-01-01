package dev.omatheusmesmo.katas.agiledt.beta.infrastructure;

import dev.omatheusmesmo.katas.agiledt.authoring.application.ChapterPublishedNotifier;
import dev.omatheusmesmo.katas.agiledt.authoring.domain.ChapterPublishedEvent;
import dev.omatheusmesmo.katas.agiledt.beta.application.BetaOutboxRepository;
import dev.omatheusmesmo.katas.agiledt.beta.domain.BetaDistributionPort;
import dev.omatheusmesmo.katas.agiledt.beta.domain.BetaOutboxEvent;
import dev.omatheusmesmo.katas.agiledt.beta.domain.OutboxEventStatus;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.Clock;
import java.util.UUID;

@ApplicationScoped
public class TransactionalOutboxBetaNotifier implements ChapterPublishedNotifier, BetaDistributionPort {

    private final BetaOutboxRepository outboxRepository;
    private final Clock clock;

    @Inject
    public TransactionalOutboxBetaNotifier(BetaOutboxRepository outboxRepository) {
        this(outboxRepository, Clock.systemUTC());
    }

    public TransactionalOutboxBetaNotifier(BetaOutboxRepository outboxRepository, Clock clock) {
        this.outboxRepository = outboxRepository;
        this.clock = clock;
    }

    @Override
    @Transactional(Transactional.TxType.MANDATORY)
    public void onBetaChapterPublished(ChapterPublishedEvent event) {
        outboxRepository.enqueue(new BetaOutboxEvent(
                event.eventId(),
                event.bookId(),
                event.chapterId(),
                event.versionNumber(),
                event.title(),
                OutboxEventStatus.PENDING,
                event.publishedAt(),
                null
        ));
    }

    @Override
    @Transactional
    public void recordChapterPublished(UUID bookId, UUID chapterId, int versionNumber) {
        outboxRepository.enqueue(new BetaOutboxEvent(
                UUID.randomUUID(),
                bookId,
                chapterId,
                versionNumber,
                "Chapter v" + versionNumber,
                OutboxEventStatus.PENDING,
                clock.instant(),
                null
        ));
    }
}
