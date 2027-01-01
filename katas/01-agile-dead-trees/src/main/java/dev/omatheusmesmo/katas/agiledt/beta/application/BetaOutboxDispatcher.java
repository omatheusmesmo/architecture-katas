package dev.omatheusmesmo.katas.agiledt.beta.application;

import dev.omatheusmesmo.katas.agiledt.beta.domain.BetaDelivery;
import dev.omatheusmesmo.katas.agiledt.beta.domain.BetaOutboxEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@ApplicationScoped
public class BetaOutboxDispatcher {

    private final BetaOutboxRepository outboxRepository;
    private final BetaSubscriptionPort subscriptionPort;
    private final BetaDeliveryRepository deliveryRepository;
    private final Clock clock;

    @Inject
    public BetaOutboxDispatcher(
            BetaOutboxRepository outboxRepository,
            BetaSubscriptionPort subscriptionPort,
            BetaDeliveryRepository deliveryRepository
    ) {
        this(outboxRepository, subscriptionPort, deliveryRepository, Clock.systemUTC());
    }

    public BetaOutboxDispatcher(
            BetaOutboxRepository outboxRepository,
            BetaSubscriptionPort subscriptionPort,
            BetaDeliveryRepository deliveryRepository,
            Clock clock
    ) {
        this.outboxRepository = outboxRepository;
        this.subscriptionPort = subscriptionPort;
        this.deliveryRepository = deliveryRepository;
        this.clock = clock;
    }

    @Transactional
    public int dispatchPending() {
        List<BetaOutboxEvent> pending = outboxRepository.findPending();
        int deliveredCount = 0;
        Instant now = clock.instant();
        for (BetaOutboxEvent event : pending) {
            deliveredCount += dispatchEvent(event);
            outboxRepository.markDispatched(event.id(), now);
        }
        return deliveredCount;
    }

    @Transactional
    public int dispatchEvent(BetaOutboxEvent event) {
        List<String> subscribers = subscriptionPort.findSubscribers(event.bookId());
        Instant now = clock.instant();
        int deliveredCount = 0;
        for (String subscriberId : subscribers) {
            BetaDelivery delivery = new BetaDelivery(
                    event.id(),
                    subscriberId,
                    event.bookId(),
                    event.chapterId(),
                    event.versionNumber(),
                    now
            );
            if (deliveryRepository.recordDeliveryIfAbsent(delivery)) {
                deliveredCount++;
            }
        }
        return deliveredCount;
    }
}
