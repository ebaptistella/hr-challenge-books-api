package com.github.ebaptistella.books.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.github.ebaptistella.books.api.dto.BookRequest;
import com.github.ebaptistella.books.domain.Book;
import com.github.ebaptistella.books.domain.BookStatus;
import com.github.ebaptistella.books.exception.BookNotFoundException;
import com.github.ebaptistella.books.exception.DuplicateIsbnException;
import com.github.ebaptistella.books.mapper.BookMapper;
import com.github.ebaptistella.books.repository.BookRepository;

/**
 * Business service for Books. ISBN uniqueness validated (409 on conflict).
 * Metric books.by.status is updated via Gauge in MetricsConfig.
 */
@Service
public class BookService {

    private final BookRepository repository;
    private final BookMapper mapper;

    public BookService(BookRepository repository, BookMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public Page<Book> list(BookStatus status, Pageable pageable) {
        if (status != null) {
            return repository.findAllByStatus(status, pageable);
        }
        return repository.findAll(pageable);
    }

    public Book findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));
    }

    public Book create(BookRequest request) {
        repository.findByIsbn(request.getIsbn()).ifPresent(b -> {
            throw new DuplicateIsbnException(request.getIsbn());
        });
        Book book = mapper.toEntity(request);
        return repository.save(book);
    }

    public Book update(Long id, BookRequest request) {
        Book book = findById(id);
        if (repository.existsByIsbnAndIdNot(request.getIsbn(), id)) {
            throw new DuplicateIsbnException(request.getIsbn());
        }
        mapper.updateEntityFromRequest(request, book);
        return repository.save(book);
    }

    public void delete(Long id) {
        Book book = findById(id);
        repository.delete(book);
    }
}
