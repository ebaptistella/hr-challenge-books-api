package com.github.ebaptistella.books.api;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Integration tests for /api/books: CRUD, validation (400), not found (404), duplicate ISBN (409).
 * Ensures all behaviors that "must be correct" are covered.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Book API Integration")
class BookControllerIntegrationTest {

    @Autowired
    private MockMvc mvc;

    private static String validBookJson(String isbn) {
        return String.format("""
                {"title":"Domain-Driven Design","author":"Eric Evans","isbn":"%s","status":"AVAILABLE","publicationYear":2016}
                """, isbn != null ? isbn : "9788550800653");
    }

    private static String validBookJson() {
        return validBookJson("9788550800653");
    }

    private static String invalidBookJsonMissingTitle() {
        return """
                {"author":"Eric Evans","isbn":"9788550800653","status":"AVAILABLE","publicationYear":2016}
                """;
    }

    private static String invalidBookJsonInvalidYear() {
        return """
                {"title":"X","author":"Y","isbn":"9788550800653","status":"AVAILABLE","publicationYear":1800}
                """;
    }

    @Nested
    @DisplayName("POST /api/books")
    class Create {
        @Test
        @DisplayName("returns 201 and book when valid")
        void success() throws Exception {
            String uniqueIsbn = "1111222233334";
            mvc.perform(post("/api/books")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(validBookJson(uniqueIsbn)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").isNumber())
                    .andExpect(jsonPath("$.title").value("Domain-Driven Design"))
                    .andExpect(jsonPath("$.isbn").value(uniqueIsbn))
                    .andExpect(jsonPath("$.status").value("AVAILABLE"));
        }

        @Test
        @DisplayName("returns 400 when required field is missing (validation)")
        void validationMissingTitle() throws Exception {
            mvc.perform(post("/api/books")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidBookJsonMissingTitle()))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.error").value("Bad Request"))
                    .andExpect(jsonPath("$.message").value(containsString("title")))
                    .andExpect(jsonPath("$.path").value("/api/books"))
                    .andExpect(jsonPath("$.timestamp").exists());
        }

        @Test
        @DisplayName("returns 400 when publication year is out of range")
        void validationInvalidYear() throws Exception {
            mvc.perform(post("/api/books")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidBookJsonInvalidYear()))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.path").value("/api/books"));
        }

        @Test
        @DisplayName("returns 409 when ISBN already exists")
        void duplicateIsbn() throws Exception {
            String duplicateIsbn = "9999888777666";
            mvc.perform(post("/api/books")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(validBookJson(duplicateIsbn)))
                    .andExpect(status().isCreated());
            mvc.perform(post("/api/books")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(validBookJson(duplicateIsbn)))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.status").value(409))
                    .andExpect(jsonPath("$.error").value("Conflict"))
                    .andExpect(jsonPath("$.message").value(containsString(duplicateIsbn)))
                    .andExpect(jsonPath("$.path").value("/api/books"));
        }
    }

    @Nested
    @DisplayName("GET /api/books")
    class List {
        @Test
        @DisplayName("returns 200 with content and totalElements")
        void success() throws Exception {
            mvc.perform(get("/api/books"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.totalElements").isNumber());
        }

        @Test
        @DisplayName("returns 200 filtered by status when status query param is set")
        void filterByStatus() throws Exception {
            mvc.perform(get("/api/books").param("status", "AVAILABLE"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.totalElements").isNumber());
        }
    }

    @Nested
    @DisplayName("GET /api/books/{id}")
    class FindById {
        @Test
        @DisplayName("returns 404 when id does not exist")
        void notFound() throws Exception {
            mvc.perform(get("/api/books/999999"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.error").value("Not Found"))
                    .andExpect(jsonPath("$.message").value(containsString("999999")))
                    .andExpect(jsonPath("$.path").value("/api/books/999999"))
                    .andExpect(jsonPath("$.timestamp").exists());
        }

        @Test
        @DisplayName("returns 200 and book when found")
        void success() throws Exception {
            String uniqueIsbn = "7777666555444";
            String location = mvc.perform(post("/api/books")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(validBookJson(uniqueIsbn)))
                    .andExpect(status().isCreated())
                    .andReturn().getResponse().getHeader("Location");
            String id = location != null ? location.replaceFirst(".*/", "") : null;
            if (id != null) {
                mvc.perform(get("/api/books/" + id))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.id").value(Long.parseLong(id)))
                        .andExpect(jsonPath("$.title").value("Domain-Driven Design"));
            }
        }
    }

    @Nested
    @DisplayName("PUT /api/books/{id}")
    class Update {
        @Test
        @DisplayName("returns 404 when id does not exist")
        void notFound() throws Exception {
            mvc.perform(put("/api/books/999999")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(validBookJson()))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.path").value("/api/books/999999"));
        }

        @Test
        @DisplayName("returns 409 when another book has same ISBN")
        void duplicateIsbn() throws Exception {
            String isbnA = "5555444433332";
            String isbnB = "5555444433331";
            mvc.perform(post("/api/books")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(validBookJson(isbnB)))
                    .andExpect(status().isCreated());
            String responseBody = mvc.perform(post("/api/books")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(validBookJson(isbnA)))
                    .andExpect(status().isCreated())
                    .andReturn().getResponse().getContentAsString();
            String idA = com.jayway.jsonpath.JsonPath.read(responseBody, "$.id").toString();
            mvc.perform(put("/api/books/" + idA)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(validBookJson(isbnB)))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.status").value(409))
                    .andExpect(jsonPath("$.error").value("Conflict"));
        }

        @Test
        @DisplayName("returns 400 when body fails validation")
        void validation() throws Exception {
            String uniqueIsbn = "6666555444333";
            String location = mvc.perform(post("/api/books")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(validBookJson(uniqueIsbn)))
                    .andExpect(status().isCreated())
                    .andReturn().getResponse().getHeader("Location");
            String id = location != null ? location.replaceFirst(".*/", "") : "1";
            mvc.perform(put("/api/books/" + id)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidBookJsonMissingTitle()))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400));
        }
    }

    @Nested
    @DisplayName("DELETE /api/books/{id}")
    class Delete {
        @Test
        @DisplayName("returns 404 when id does not exist")
        void notFound() throws Exception {
            mvc.perform(delete("/api/books/999999"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.path").value("/api/books/999999"));
        }

        @Test
        @DisplayName("returns 204 when book exists")
        void success() throws Exception {
            String location = mvc.perform(post("/api/books")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"title\":\"To Delete\",\"author\":\"A\",\"isbn\":\"1111111111111\",\"status\":\"AVAILABLE\",\"publicationYear\":2000}"))
                    .andExpect(status().isCreated())
                    .andReturn().getResponse().getHeader("Location");
            String id = location != null ? location.replaceFirst(".*/", "") : "1";
            mvc.perform(delete("/api/books/" + id))
                    .andExpect(status().isNoContent());
        }
    }

    @Nested
    @DisplayName("StandardError format (contract)")
    class ErrorFormat {
        @Test
        @DisplayName("404 response has timestamp, status, error, message, path")
        void errorResponseHasRequiredFields() throws Exception {
            mvc.perform(get("/api/books/999999"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.timestamp").exists())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.error").exists())
                    .andExpect(jsonPath("$.message").exists())
                    .andExpect(jsonPath("$.path").value("/api/books/999999"));
        }
    }
}
