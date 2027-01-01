package dev.omatheusmesmo.katas.agiledt.catalog.application;

import dev.omatheusmesmo.katas.agiledt.beta.application.BetaSubscriptionPort;
import dev.omatheusmesmo.katas.agiledt.catalog.domain.Book;
import dev.omatheusmesmo.katas.agiledt.catalog.domain.BookFormat;
import dev.omatheusmesmo.katas.agiledt.catalog.domain.PrintOrderPort;
import dev.omatheusmesmo.katas.agiledt.catalog.domain.PurchaseOrder;
import dev.omatheusmesmo.katas.agiledt.catalog.domain.RoyaltyReportingPort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.Clock;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class CatalogService {

    private final BookRepository bookRepository;
    private final OrderRepository orderRepository;
    private final PrintOrderPort printOrderPort;
    private final RoyaltyReportingPort royaltyReportingPort;
    private final BetaSubscriptionPort betaSubscriptionPort;
    private final Clock clock;

    @Inject
    public CatalogService(
            BookRepository bookRepository,
            OrderRepository orderRepository,
            PrintOrderPort printOrderPort,
            RoyaltyReportingPort royaltyReportingPort,
            BetaSubscriptionPort betaSubscriptionPort
    ) {
        this(bookRepository, orderRepository, printOrderPort, royaltyReportingPort, betaSubscriptionPort, Clock.systemUTC());
    }

    public CatalogService(
            BookRepository bookRepository,
            OrderRepository orderRepository,
            PrintOrderPort printOrderPort,
            RoyaltyReportingPort royaltyReportingPort,
            BetaSubscriptionPort betaSubscriptionPort,
            Clock clock
    ) {
        this.bookRepository = bookRepository;
        this.orderRepository = orderRepository;
        this.printOrderPort = printOrderPort;
        this.royaltyReportingPort = royaltyReportingPort;
        this.betaSubscriptionPort = betaSubscriptionPort;
        this.clock = clock;
    }

    @Transactional
    public Book registerBook(String title, String authorName, long priceCents, boolean betaEnabled) {
        Book book = Book.create(title, authorName, priceCents, betaEnabled);
        return bookRepository.save(book);
    }

    public Book getBook(UUID bookId) {
        return bookRepository.findById(bookId)
                .orElseThrow(() -> new BookNotFoundException(bookId));
    }

    public List<Book> listBooks() {
        return bookRepository.findAll();
    }

    @Transactional
    public PurchaseOrder purchaseBook(UUID bookId, String customerId, BookFormat format) {
        Book book = getBook(bookId);
        PurchaseOrder order = PurchaseOrder.place(book, customerId, format, clock.instant());
        PurchaseOrder saved = orderRepository.save(order);
        if (format == BookFormat.PHYSICAL) {
            printOrderPort.submitPrintOrder(book.getId(), 1);
        }
        if (format == BookFormat.BETA) {
            betaSubscriptionPort.subscribe(book.getId(), customerId);
        }
        royaltyReportingPort.reportSale(book.getId(), format, book.getPriceCents());
        return saved;
    }
}
