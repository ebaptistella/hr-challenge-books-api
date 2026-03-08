package com.github.ebaptistella.books.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.github.ebaptistella.books.api.dto.BookRequest;
import com.github.ebaptistella.books.api.dto.BookResponse;
import com.github.ebaptistella.books.domain.Book;
import com.github.ebaptistella.books.domain.BookStatus;

/**
 * Unit tests for MapStruct-generated BookMapper.
 * Uses the generated implementation directly (no Spring context).
 */
@DisplayName("BookMapper")
class BookMapperTest {

    private final BookMapper mapper = new BookMapperImpl();

    private static BookRequest validRequest() {
        BookRequest r = new BookRequest();
        r.setTitle("Clean Code");
        r.setAuthor("Robert Martin");
        r.setIsbn("9780132350884");
        r.setStatus(BookStatus.BORROWED);
        r.setPublicationYear(2008);
        return r;
    }

    @Test
    @DisplayName("toEntity maps all fields from request")
    void toEntity_mapsAllFields() {
        BookRequest request = validRequest();

        Book entity = mapper.toEntity(request);

        assertThat(entity).isNotNull();
        assertThat(entity.getId()).isNull();
        assertThat(entity.getTitle()).isEqualTo(request.getTitle());
        assertThat(entity.getAuthor()).isEqualTo(request.getAuthor());
        assertThat(entity.getIsbn()).isEqualTo(request.getIsbn());
        assertThat(entity.getStatus()).isEqualTo(request.getStatus());
        assertThat(entity.getPublicationYear()).isEqualTo(request.getPublicationYear());
    }

    @Test
    @DisplayName("toEntity returns null when request is null")
    void toEntity_nullRequest() {
        assertThat(mapper.toEntity(null)).isNull();
    }

    @Test
    @DisplayName("updateEntityFromRequest updates all fields and preserves id")
    void updateEntityFromRequest_preservesIdAndUpdatesFields() {
        Book existing = new Book();
        existing.setId(42L);
        existing.setTitle("Old");
        existing.setAuthor("Old Author");
        existing.setIsbn("111");
        existing.setStatus(BookStatus.RESERVED);
        existing.setPublicationYear(2000);

        BookRequest request = validRequest();

        mapper.updateEntityFromRequest(request, existing);

        assertThat(existing.getId()).isEqualTo(42L);
        assertThat(existing.getTitle()).isEqualTo(request.getTitle());
        assertThat(existing.getAuthor()).isEqualTo(request.getAuthor());
        assertThat(existing.getIsbn()).isEqualTo(request.getIsbn());
        assertThat(existing.getStatus()).isEqualTo(request.getStatus());
        assertThat(existing.getPublicationYear()).isEqualTo(request.getPublicationYear());
    }

    @Test
    @DisplayName("updateEntityFromRequest does nothing when request is null")
    void updateEntityFromRequest_nullRequest() {
        Book existing = new Book();
        existing.setId(1L);
        existing.setTitle("Keep");

        mapper.updateEntityFromRequest(null, existing);

        assertThat(existing.getTitle()).isEqualTo("Keep");
    }

    @Test
    @DisplayName("toResponse maps all fields from entity")
    void toResponse_mapsAllFields() {
        Book book = new Book();
        book.setId(1L);
        book.setTitle("Clean Code");
        book.setAuthor("Robert Martin");
        book.setIsbn("9780132350884");
        book.setStatus(BookStatus.AVAILABLE);
        book.setPublicationYear(2008);

        BookResponse response = mapper.toResponse(book);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getTitle()).isEqualTo(book.getTitle());
        assertThat(response.getAuthor()).isEqualTo(book.getAuthor());
        assertThat(response.getIsbn()).isEqualTo(book.getIsbn());
        assertThat(response.getStatus()).isEqualTo(book.getStatus());
        assertThat(response.getPublicationYear()).isEqualTo(book.getPublicationYear());
    }

    @Test
    @DisplayName("toResponse returns null when entity is null")
    void toResponse_nullEntity() {
        assertThat(mapper.toResponse(null)).isNull();
    }
}
