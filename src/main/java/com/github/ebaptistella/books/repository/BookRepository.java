package com.github.ebaptistella.books.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.github.ebaptistella.books.domain.Book;
import com.github.ebaptistella.books.domain.BookStatus;

import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    Optional<Book> findByIsbn(String isbn);

    boolean existsByIsbnAndIdNot(String isbn, Long id);

    Page<Book> findAllByStatus(BookStatus status, Pageable pageable);

    long countByStatus(BookStatus status);
}
