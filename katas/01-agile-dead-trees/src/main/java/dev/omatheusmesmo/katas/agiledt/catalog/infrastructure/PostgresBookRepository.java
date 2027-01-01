package dev.omatheusmesmo.katas.agiledt.catalog.infrastructure;

import dev.omatheusmesmo.katas.agiledt.catalog.application.BookRepository;
import dev.omatheusmesmo.katas.agiledt.catalog.domain.Book;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class PostgresBookRepository implements BookRepository {

    private final EntityManager entityManager;

    @Inject
    public PostgresBookRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    @Transactional
    public Book save(Book book) {
        BookEntity entity = BookEntity.fromDomain(book);
        entityManager.persist(entity);
        entityManager.flush();
        return entity.toDomain();
    }

    @Override
    public Optional<Book> findById(UUID id) {
        return Optional.ofNullable(entityManager.find(BookEntity.class, id))
                .map(BookEntity::toDomain);
    }

    @Override
    public List<Book> findAll() {
        return entityManager.createQuery("SELECT b FROM BookEntity b ORDER BY b.title ASC", BookEntity.class)
                .getResultList()
                .stream()
                .map(BookEntity::toDomain)
                .toList();
    }
}
