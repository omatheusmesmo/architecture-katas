package dev.omatheusmesmo.katas.agiledt.catalog.application;

import dev.omatheusmesmo.katas.agiledt.catalog.domain.Book;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BookRepository {

    Book save(Book book);

    Optional<Book> findById(UUID id);

    List<Book> findAll();
}
