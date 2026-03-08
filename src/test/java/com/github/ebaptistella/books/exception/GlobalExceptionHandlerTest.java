package com.github.ebaptistella.books.exception;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import com.github.ebaptistella.books.api.dto.BookRequest;
import com.github.ebaptistella.books.api.dto.StandardError;

import jakarta.servlet.http.HttpServletRequest;

@ExtendWith(MockitoExtension.class)
@DisplayName("GlobalExceptionHandler")
class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Mock
    private HttpServletRequest request;

    @Nested
    @DisplayName("bookNotFound")
    class BookNotFound {
        @Test
        @DisplayName("returns 404 and StandardError with message and path")
        void returns404() {
            when(request.getRequestURI()).thenReturn("/api/books/999");
            BookNotFoundException ex = new BookNotFoundException(999L);

            ResponseEntity<StandardError> response = handler.bookNotFound(ex, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
            StandardError body = response.getBody();
            assertThat(body).isNotNull();
            assertThat(body.getStatus()).isEqualTo(404);
            assertThat(body.getError()).isEqualTo("Not Found");
            assertThat(body.getMessage()).contains("999");
            assertThat(body.getPath()).isEqualTo("/api/books/999");
            assertThat(body.getTimestamp()).isNotNull();
        }
    }

    @Nested
    @DisplayName("duplicateIsbn")
    class DuplicateIsbn {
        @Test
        @DisplayName("returns 409 and StandardError with message and path")
        void returns409() {
            when(request.getRequestURI()).thenReturn("/api/books");
            DuplicateIsbnException ex = new DuplicateIsbnException("9788550800653");

            ResponseEntity<StandardError> response = handler.duplicateIsbn(ex, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
            StandardError body = response.getBody();
            assertThat(body).isNotNull();
            assertThat(body.getStatus()).isEqualTo(409);
            assertThat(body.getError()).isEqualTo("Conflict");
            assertThat(body.getMessage()).contains("9788550800653");
            assertThat(body.getPath()).isEqualTo("/api/books");
        }
    }

    @Nested
    @DisplayName("validation")
    class Validation {
        @Test
        @DisplayName("returns 400 and StandardError with field errors")
        void returns400() throws Exception {
            when(request.getRequestURI()).thenReturn("/api/books");
            BindingResult bindingResult = new org.springframework.validation.BeanPropertyBindingResult(new BookRequest(), "bookRequest");
            bindingResult.rejectValue("title", "NotBlank", "Title is required");
            MethodArgumentNotValidException ex = new MethodArgumentNotValidException(null, bindingResult);

            ResponseEntity<StandardError> response = handler.validation(ex, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            StandardError body = response.getBody();
            assertThat(body).isNotNull();
            assertThat(body.getStatus()).isEqualTo(400);
            assertThat(body.getError()).isEqualTo("Bad Request");
            assertThat(body.getMessage()).contains("title");
            assertThat(body.getPath()).isEqualTo("/api/books");
        }
    }
}
