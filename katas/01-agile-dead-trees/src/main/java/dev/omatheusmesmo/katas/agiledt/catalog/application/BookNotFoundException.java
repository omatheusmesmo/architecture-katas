package dev.omatheusmesmo.katas.agiledt.catalog.application;

import java.util.UUID;

public class BookNotFoundException extends RuntimeException {

    public BookNotFoundException(UUID bookId) {
        super("Book " + bookId + " not found");
    }
}
