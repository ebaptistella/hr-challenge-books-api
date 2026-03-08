package com.github.ebaptistella.books.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import com.github.ebaptistella.books.api.dto.BookRequest;
import com.github.ebaptistella.books.domain.Book;
import com.github.ebaptistella.books.domain.BookStatus;
import com.github.ebaptistella.books.exception.BookNotFoundException;
import com.github.ebaptistella.books.exception.DuplicateIsbnException;
import com.github.ebaptistella.books.mapper.BookMapper;
import com.github.ebaptistella.books.repository.BookRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("BookService")
class BookServiceTest {

    @Mock
    private BookRepository repository;

    @Mock
    private BookMapper mapper;

    @InjectMocks
    private BookService service;

    private static BookRequest validRequest() {
        BookRequest r = new BookRequest();
        r.setTitle("Domain-Driven Design");
        r.setAuthor("Eric Evans");
        r.setIsbn("9788550800653");
        r.setStatus(BookStatus.AVAILABLE);
        r.setPublicationYear(2016);
        return r;
    }

    private static Book savedBook(Long id) {
        Book b = new Book();
        b.setId(id);
        b.setTitle("Domain-Driven Design");
        b.setAuthor("Eric Evans");
        b.setIsbn("9788550800653");
        b.setStatus(BookStatus.AVAILABLE);
        b.setPublicationYear(2016);
        return b;
    }

    @Nested
    @DisplayName("list")
    class List {
        @Test
        @DisplayName("returns all when status is null")
        void listAll() {
            Page<Book> page = new PageImpl<>(java.util.List.of(savedBook(1L)));
            when(repository.findAll(any(Pageable.class))).thenReturn(page);

            Page<Book> result = service.list(null, Pageable.unpaged());

            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).getId()).isEqualTo(1L);
            verify(repository).findAll(any(Pageable.class));
        }

        @Test
        @DisplayName("filters by status when status is provided")
        void listByStatus() {
            Page<Book> page = new PageImpl<>(java.util.List.of(savedBook(1L)));
            when(repository.findAllByStatus(eq(BookStatus.AVAILABLE), any(Pageable.class))).thenReturn(page);

            Page<Book> result = service.list(BookStatus.AVAILABLE, Pageable.unpaged());

            assertThat(result.getContent()).hasSize(1);
            verify(repository).findAllByStatus(BookStatus.AVAILABLE, Pageable.unpaged());
        }
    }

    @Nested
    @DisplayName("findById")
    class FindById {
        @Test
        @DisplayName("returns book when found")
        void found() {
            Book book = savedBook(1L);
            when(repository.findById(1L)).thenReturn(Optional.of(book));

            Book result = service.findById(1L);

            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(1L);
        }

        @Test
        @DisplayName("throws BookNotFoundException when not found")
        void notFound() {
            when(repository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.findById(999L))
                    .isInstanceOf(BookNotFoundException.class)
                    .hasMessageContaining("999");
        }
    }

    @Nested
    @DisplayName("create")
    class Create {
        @Test
        @DisplayName("saves and returns book when ISBN is unique")
        void success() {
            BookRequest request = validRequest();
            when(repository.findByIsbn(request.getIsbn())).thenReturn(Optional.empty());
            Book entity = new Book();
            when(mapper.toEntity(request)).thenReturn(entity);
            when(repository.save(entity)).thenReturn(savedBook(1L));

            Book result = service.create(request);

            assertThat(result.getId()).isEqualTo(1L);
            verify(repository).save(entity);
        }

        @Test
        @DisplayName("throws DuplicateIsbnException when ISBN already exists")
        void duplicateIsbn() {
            BookRequest request = validRequest();
            when(repository.findByIsbn(request.getIsbn())).thenReturn(Optional.of(savedBook(1L)));

            assertThatThrownBy(() -> service.create(request))
                    .isInstanceOf(DuplicateIsbnException.class)
                    .hasMessageContaining(request.getIsbn());
        }
    }

    @Nested
    @DisplayName("update")
    class Update {
        @Test
        @DisplayName("updates and returns book when found and ISBN unique")
        void success() {
            Book existing = savedBook(1L);
            BookRequest request = validRequest();
            request.setTitle("Updated Title");
            when(repository.findById(1L)).thenReturn(Optional.of(existing));
            when(repository.existsByIsbnAndIdNot(request.getIsbn(), 1L)).thenReturn(false);
            when(repository.save(existing)).thenReturn(existing);

            Book result = service.update(1L, request);

            verify(mapper).updateEntityFromRequest(request, existing);
            verify(repository).save(existing);
        }

        @Test
        @DisplayName("throws BookNotFoundException when book does not exist")
        void notFound() {
            when(repository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.update(999L, validRequest()))
                    .isInstanceOf(BookNotFoundException.class);
        }

        @Test
        @DisplayName("throws DuplicateIsbnException when another book has same ISBN")
        void duplicateIsbn() {
            Book existing = savedBook(1L);
            BookRequest request = validRequest();
            request.setIsbn("9999999999999");
            when(repository.findById(1L)).thenReturn(Optional.of(existing));
            when(repository.existsByIsbnAndIdNot("9999999999999", 1L)).thenReturn(true);

            assertThatThrownBy(() -> service.update(1L, request))
                    .isInstanceOf(DuplicateIsbnException.class);
        }
    }

    @Nested
    @DisplayName("delete")
    class Delete {
        @Test
        @DisplayName("deletes when book exists")
        void success() {
            Book book = savedBook(1L);
            when(repository.findById(1L)).thenReturn(Optional.of(book));

            service.delete(1L);

            verify(repository).delete(book);
        }

        @Test
        @DisplayName("throws BookNotFoundException when book does not exist")
        void notFound() {
            when(repository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.delete(999L))
                    .isInstanceOf(BookNotFoundException.class);
        }
    }
}
