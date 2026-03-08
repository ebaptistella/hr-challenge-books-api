package com.github.ebaptistella.books.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.github.ebaptistella.books.api.dto.BookRequest;
import com.github.ebaptistella.books.api.dto.BookResponse;
import com.github.ebaptistella.books.domain.BookStatus;
import com.github.ebaptistella.books.mapper.BookMapper;
import com.github.ebaptistella.books.service.BookService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/books")
@Tag(name = "Books", description = "Book catalog CRUD")
public class BookController {

        private final BookService service;
        private final BookMapper mapper;

        public BookController(BookService service, BookMapper mapper) {
                this.service = service;
                this.mapper = mapper;
        }

        private static final Set<String> ALLOWED_SORT_PROPERTIES = Set.of("id", "title", "author", "isbn", "status",
                        "publicationYear");

        @GetMapping
        @Operation(summary = "List books", description = "List all with optional status filter (query: ?status=AVAILABLE). Sort by: id, title, author, isbn, status, publicationYear.")
        public ResponseEntity<Map<String, Object>> list(
                        @RequestParam(required = false) BookStatus status,
                        @PageableDefault(size = 20, sort = "id") Pageable pageable) {
                Pageable safePageable = toSafePageable(pageable);
                var page = service.list(status, safePageable);
                List<BookResponse> content = page.getContent().stream().map(mapper::toResponse).toList();
                Map<String, Object> body = new HashMap<>();
                body.put("content", content);
                body.put("totalElements", page.getTotalElements());
                return ResponseEntity.ok(body);
        }

        @GetMapping("/{id}")
        @Operation(summary = "Find by ID")
        public ResponseEntity<BookResponse> findById(@PathVariable Long id) {
                var book = service.findById(id);
                return ResponseEntity.ok(mapper.toResponse(book));
        }

        @PostMapping
        @Operation(summary = "Create book", description = "Creates a new book. ISBN must be unique.", requestBody = @RequestBody(content = @Content(schema = @Schema(implementation = BookRequest.class), examples = @ExampleObject(name = "Create book", value = "{\"title\":\"Domain-Driven Design\",\"author\":\"Eric Evans\",\"isbn\":\"9788550800653\",\"status\":\"AVAILABLE\",\"publicationYear\":2016}"))), responses = {
                        @ApiResponse(responseCode = "201", description = "Book created", content = @Content(schema = @Schema(implementation = BookResponse.class), examples = @ExampleObject(value = "{\"id\":1,\"title\":\"Domain-Driven Design\",\"author\":\"Eric Evans\",\"isbn\":\"9788550800653\",\"status\":\"AVAILABLE\",\"publicationYear\":2016}"))),
                        @ApiResponse(responseCode = "400", description = "Validation error (missing or invalid fields)"),
                        @ApiResponse(responseCode = "409", description = "Conflict - ISBN already registered")
        })
        public ResponseEntity<BookResponse> create(
                        @Valid @org.springframework.web.bind.annotation.RequestBody BookRequest request) {
                var book = service.create(request);
                return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(book));
        }

        @PutMapping("/{id}")
        @Operation(summary = "Update book", description = "Updates an existing book by ID. ISBN must remain unique (excluding current book).", requestBody = @RequestBody(content = @Content(schema = @Schema(implementation = BookRequest.class), examples = @ExampleObject(name = "Update book", value = "{\"title\":\"Domain-Driven Design\",\"author\":\"Eric Evans\",\"isbn\":\"9788550800653\",\"status\":\"BORROWED\",\"publicationYear\":2016}"))), responses = {
                        @ApiResponse(responseCode = "200", description = "Book updated", content = @Content(schema = @Schema(implementation = BookResponse.class), examples = @ExampleObject(value = "{\"id\":1,\"title\":\"Domain-Driven Design\",\"author\":\"Eric Evans\",\"isbn\":\"9788550800653\",\"status\":\"BORROWED\",\"publicationYear\":2016}"))),
                        @ApiResponse(responseCode = "400", description = "Validation error"),
                        @ApiResponse(responseCode = "404", description = "Book not found"),
                        @ApiResponse(responseCode = "409", description = "Conflict - ISBN already used by another book")
        })
        public ResponseEntity<BookResponse> update(@PathVariable Long id,
                        @Valid @org.springframework.web.bind.annotation.RequestBody BookRequest request) {
                var book = service.update(id, request);
                return ResponseEntity.ok(mapper.toResponse(book));
        }

        @DeleteMapping("/{id}")
        @Operation(summary = "Delete book")
        public ResponseEntity<Void> delete(@PathVariable Long id) {
                service.delete(id);
                return ResponseEntity.noContent().build();
        }

        /**
         * Builds a Pageable that only allows sorting by Book entity properties.
         * Avoids PropertyReferenceException when client sends invalid sort (e.g.
         * sort=string from Swagger).
         */
        private static Pageable toSafePageable(Pageable pageable) {
                var orders = pageable.getSort().stream()
                                .filter(order -> ALLOWED_SORT_PROPERTIES.contains(order.getProperty()))
                                .toList();
                Sort sort = orders.isEmpty() ? Sort.by("id") : Sort.by(orders);
                return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
        }
}
