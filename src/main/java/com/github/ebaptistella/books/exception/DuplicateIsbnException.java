package com.github.ebaptistella.books.exception;

/**
 * Thrown when a book with the same ISBN already exists (POST or PUT).
 * Handled in GlobalExceptionHandler returning 409 Conflict.
 */
public class DuplicateIsbnException extends RuntimeException {

    public DuplicateIsbnException(String isbn) {
        super("A book with ISBN already exists: " + isbn);
    }
}
