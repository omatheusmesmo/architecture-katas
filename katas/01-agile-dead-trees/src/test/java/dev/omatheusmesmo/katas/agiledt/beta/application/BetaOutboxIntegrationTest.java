package dev.omatheusmesmo.katas.agiledt.beta.application;

import dev.omatheusmesmo.katas.agiledt.authoring.application.AuthoringService;
import dev.omatheusmesmo.katas.agiledt.authoring.domain.Chapter;
import dev.omatheusmesmo.katas.agiledt.authoring.domain.IllegalChapterTransitionException;
import dev.omatheusmesmo.katas.agiledt.beta.domain.BetaOutboxEvent;
import dev.omatheusmesmo.katas.agiledt.beta.domain.OutboxEventStatus;
import dev.omatheusmesmo.katas.agiledt.catalog.application.CatalogService;
import dev.omatheusmesmo.katas.agiledt.catalog.domain.Book;
import dev.omatheusmesmo.katas.agiledt.catalog.domain.BookFormat;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
class BetaOutboxIntegrationTest {

    @Inject
    CatalogService catalogService;

    @Inject
    AuthoringService authoringService;

    @Inject
    BetaOutboxRepository outboxRepository;

    @Inject
    BetaDeliveryRepository deliveryRepository;

    @Inject
    BetaOutboxDispatcher outboxDispatcher;

    @Test
    void publishingBetaChapterRecordsOutboxAndDispatchesIdempotently() {
        Book book = catalogService.registerBook("Modular Monoliths", "Matheus", 4900, true);
        String customer1 = "customer-" + UUID.randomUUID();
        String customer2 = "customer-" + UUID.randomUUID();
        catalogService.purchaseBook(book.getId(), customer1, BookFormat.BETA);
        catalogService.purchaseBook(book.getId(), customer2, BookFormat.BETA);

        Chapter chapter = authoringService.createDraft(book.getId(), 1, "Transactional Outbox", "Eliminate dual writes");
        authoringService.submitForTechnicalReview(book.getId(), chapter.getId());
        authoringService.approveTechnicalReview(book.getId(), chapter.getId());
        authoringService.publishBeta(book.getId(), chapter.getId());

        List<BetaOutboxEvent> pendingForChapter = outboxRepository.findPending().stream()
                .filter(event -> event.chapterId().equals(chapter.getId()))
                .toList();
        assertEquals(1, pendingForChapter.size());
        BetaOutboxEvent event = pendingForChapter.getFirst();
        assertEquals(OutboxEventStatus.PENDING, event.status());
        assertEquals(book.getId(), event.bookId());

        int dispatchedCount = outboxDispatcher.dispatchPending();
        assertTrue(dispatchedCount >= 2);
        assertTrue(outboxRepository.findPending().stream()
                .noneMatch(pending -> pending.id().equals(event.id())));
        assertEquals(1, deliveryRepository.findBySubscriber(customer1).size());
        assertEquals(1, deliveryRepository.findBySubscriber(customer2).size());

        // Simulate redelivery of the exact same outbox event
        int redelivered = outboxDispatcher.dispatchEvent(event);
        assertEquals(0, redelivered);
        assertEquals(1, deliveryRepository.findBySubscriber(customer1).size());
        assertEquals(1, deliveryRepository.findBySubscriber(customer2).size());
    }

    @Test
    void failedBetaPublishDoesNotWriteOutboxEvent() {
        Book book = catalogService.registerBook("Strict Workflows", "Matheus", 3900, true);
        Chapter draft = authoringService.createDraft(book.getId(), 1, "Draft", "Not reviewed yet");

        assertThrows(IllegalChapterTransitionException.class,
                () -> authoringService.publishBeta(book.getId(), draft.getId()));

        assertTrue(outboxRepository.findByChapterId(draft.getId()).isEmpty());
    }
}
