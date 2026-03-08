package com.github.ebaptistella.books.exception;

/**
 * Thrown when a book is not found by ID (GET, PUT, DELETE).
 * Handled in GlobalExceptionHandler returning 404 Not Found.
 */
public class BookNotFoundException extends RuntimeException {

    public BookNotFoundException(Long id) {
        super("Book with id " + id + " not found");
    }
}
