package com.github.ebaptistella.books.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

import com.github.ebaptistella.books.api.dto.BookRequest;
import com.github.ebaptistella.books.api.dto.BookResponse;
import com.github.ebaptistella.books.domain.Book;

/**
 * MapStruct mapper: DTO ↔ Domain for Book.
 * Implementation is generated at compile time (type-safe, no reflection).
 */
@Mapper(componentModel = "spring")
public interface BookMapper {

    /**
     * Creates a new entity from the request (e.g. for create).
     * Id is not set; persistence layer will generate it.
     */
    Book toEntity(BookRequest request);

    /**
     * Updates an existing entity from the request (e.g. for update).
     * Id and other fields not present in request are left unchanged.
     */
    void updateEntityFromRequest(BookRequest request, @MappingTarget Book book);

    /**
     * Maps domain entity to API response DTO.
     */
    BookResponse toResponse(Book book);
}
