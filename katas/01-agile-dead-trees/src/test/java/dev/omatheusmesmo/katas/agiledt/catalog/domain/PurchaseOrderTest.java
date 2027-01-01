package dev.omatheusmesmo.katas.agiledt.catalog.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PurchaseOrderTest {

    private static final Instant NOW = Instant.parse("2027-01-01T12:00:00Z");

    @Test
    void bookCreationValidatesRequiredFields() {
        assertThrows(IllegalArgumentException.class, () -> Book.create(" ", "Author", 1000, true));
        assertThrows(IllegalArgumentException.class, () -> Book.create("Title", "", 1000, true));
        assertThrows(IllegalArgumentException.class, () -> Book.create("Title", "Author", 0, true));
        assertThrows(IllegalArgumentException.class, () -> Book.create("Title", "Author", -50, false));

        Book book = Book.create("Agile Architecture", "Matheus", 4990, true);
        assertNotNull(book.getId());
        assertEquals("Agile Architecture", book.getTitle());
        assertEquals("Matheus", book.getAuthorName());
        assertEquals(4990, book.getPriceCents());
        assertTrue(book.isBetaEnabled());
    }

    @Test
    void purchasingBetaThrowsWhenBetaIsNotEnabled() {
        Book book = Book.create("Final Edition", "Matheus", 3990, false);

        assertThrows(IllegalStateException.class,
                () -> PurchaseOrder.place(book, "customer-1", BookFormat.BETA, NOW));
    }

    @Test
    void purchasingAllowedFormatsCapturesBookPrice() {
        Book book = Book.create("Early Access Book", "Matheus", 5990, true);

        PurchaseOrder ebook = PurchaseOrder.place(book, "c1", BookFormat.EBOOK, NOW);
        PurchaseOrder physical = PurchaseOrder.place(book, "c2", BookFormat.PHYSICAL, NOW);
        PurchaseOrder beta = PurchaseOrder.place(book, "c3", BookFormat.BETA, NOW);

        assertEquals(5990, ebook.getAmountCents());
        assertEquals(BookFormat.EBOOK, ebook.getFormat());
        assertEquals(5990, physical.getAmountCents());
        assertEquals(BookFormat.PHYSICAL, physical.getFormat());
        assertEquals(5990, beta.getAmountCents());
        assertEquals(BookFormat.BETA, beta.getFormat());
    }
}
