package dev.omatheusmesmo.katas.agiledt.catalog.infrastructure;

import dev.omatheusmesmo.katas.agiledt.catalog.domain.Book;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(schema = "catalog", name = "books")
class BookEntity {

    @Id
    UUID id;

    @Column(nullable = false, length = 255)
    String title;

    @Column(name = "author_name", nullable = false, length = 255)
    String authorName;

    @Column(name = "price_cents", nullable = false)
    long priceCents;

    @Column(name = "beta_enabled", nullable = false)
    boolean betaEnabled;

    static BookEntity fromDomain(Book book) {
        BookEntity entity = new BookEntity();
        entity.id = book.getId();
        entity.title = book.getTitle();
        entity.authorName = book.getAuthorName();
        entity.priceCents = book.getPriceCents();
        entity.betaEnabled = book.isBetaEnabled();
        return entity;
    }

    Book toDomain() {
        return Book.reconstitute(id, title, authorName, priceCents, betaEnabled);
    }
}
