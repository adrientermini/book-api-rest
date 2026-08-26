package com.book.controller;

import com.book.dto.BookDto;
import com.book.dto.BookListDisplayDto;
import com.book.service.BookService;
import com.book.utils.enums.GenreEnum;
import com.book.utils.enums.LanguageEnum;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import jakarta.ws.rs.NotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.willDoNothing;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.when;

@QuarkusTest
@TestSecurity(user = "admin", roles = "admin")
class BookControllerTest {

    @InjectMock
    BookService bookService;

    @Test
    @DisplayName("GET /api/books - Should return all books")
    void getAllBooks_shouldReturnAllBooks() {
        BookListDisplayDto book = new BookListDisplayDto(1L, "Les Misérables", GenreEnum.FICTION, LocalDate.of(1862, 1, 1), LanguageEnum.FR, 1L, "Victor Hugo");

        when(bookService.getAllBooks()).thenReturn(List.of(book));

        given()
                .when().get("/api/books")
                .then()
                .statusCode(200)
                .body("$.size()", is(1))
                .body("[0].id", is(1))
                .body("[0].title", is("Les Misérables"))
                .body("[0].genre", is("FICTION"))
                .body("[0].author", is("Victor Hugo"));
    }

    @Test
    @DisplayName("GET /api/books - Should return empty list")
    void getAllBooks_shouldReturnEmptyList() {
        when(bookService.getAllBooks()).thenReturn(List.of());

        given()
                .when().get("/api/books")
                .then()
                .statusCode(200)
                .body("$.size()", is(0));
    }

    @Test
    @DisplayName("GET /api/books/search - Should return books matching filters")
    void searchByFilters_shouldReturnFilteredBooks() {
        BookListDisplayDto book = new BookListDisplayDto(1L, "Les Misérables", GenreEnum.FICTION, LocalDate.of(1862, 1, 1), LanguageEnum.FR, 1L, "Victor Hugo");

        when(bookService.searchByFilters(any())).thenReturn(List.of(book));

        given()
                .queryParam("title", "Misérables")
                .queryParam("genre", "FICTION")
                .when().get("/api/books/search")
                .then()
                .statusCode(200)
                .body("$.size()", is(1))
                .body("[0].title", is("Les Misérables"));
    }

    @Test
    @DisplayName("GET /api/books/search - Should return empty list when no match")
    void searchByFilters_shouldReturnEmptyListWhenNoMatch() {
        when(bookService.searchByFilters(any())).thenReturn(List.of());

        given()
                .queryParam("title", "Unknown")
                .when().get("/api/books/search")
                .then()
                .statusCode(200)
                .body("$.size()", is(0));
    }

    @Test
    @DisplayName("POST /api/books - Should create book and return 201")
    void createBook_shouldCreateAndReturn201() {
        when(bookService.createBook(any(BookDto.class))).thenReturn(1L);

        given()
                .contentType("application/json")
                .body("""
                        {
                            "title": "Les Misérables",
                            "genre": "FICTION",
                            "releaseDate": "1862-01-01",
                            "originalLanguage": "FR",
                            "authorId": 1
                        }
                        """)
                .when().post("/api/books")
                .then()
                .statusCode(201)
                .header("Location", containsString("/api/books/1"))
                .body(is("1"));
    }

    @Test
    @DisplayName("POST /api/books - Should return 404 when author not found")
    void createBook_shouldReturn404WhenAuthorNotFound() {
        when(bookService.createBook(any(BookDto.class)))
                .thenThrow(new NotFoundException("Author not found with id: 999"));

        given()
                .contentType("application/json")
                .body("""
                        {
                            "title": "Les Misérables",
                            "genre": "FICTION",
                            "releaseDate": "1862-01-01",
                            "originalLanguage": "FR",
                            "authorId": 999
                        }
                        """)
                .when().post("/api/books")
                .then()
                .statusCode(404);
    }

    @Test
    @DisplayName("PUT /api/books/{id} - Should update book and return 200")
    void updateBook_shouldUpdateAndReturn200() {
        when(bookService.updateBook(eq(1L), any(BookDto.class))).thenReturn(1L);

        given()
                .contentType("application/json")
                .body("""
                        {
                            "title": "Les Misérables - Updated",
                            "genre": "FICTION",
                            "releaseDate": "1862-01-01",
                            "originalLanguage": "FR",
                            "authorId": 1
                        }
                        """)
                .when().put("/api/books/1")
                .then()
                .statusCode(200)
                .body(is("1"));
    }

    @Test
    @DisplayName("PUT /api/books/{id} - Should return 404 when book not found")
    void updateBook_shouldReturn404WhenBookNotFound() {
        when(bookService.updateBook(eq(999L), any(BookDto.class)))
                .thenThrow(new NotFoundException("Book not found with id: 999"));

        given()
                .contentType("application/json")
                .body("""
                        {
                            "title": "Les Misérables",
                            "genre": "FICTION",
                            "releaseDate": "1862-01-01",
                            "originalLanguage": "FR",
                            "authorId": 1
                        }
                        """)
                .when().put("/api/books/999")
                .then()
                .statusCode(404);
    }

    @Test
    @DisplayName("PUT /api/books/{id} - Should return 404 when author not found")
    void updateBook_shouldReturn404WhenAuthorNotFound() {
        when(bookService.updateBook(eq(1L), any(BookDto.class)))
                .thenThrow(new NotFoundException("Author not found with id: 999"));

        given()
                .contentType("application/json")
                .body("""
                        {
                            "title": "Les Misérables",
                            "genre": "FICTION",
                            "releaseDate": "1862-01-01",
                            "originalLanguage": "FR",
                            "authorId": 999
                        }
                        """)
                .when().put("/api/books/1")
                .then()
                .statusCode(404);
    }

    @Test
    @DisplayName("DELETE /api/books/{id} - Should delete book and return 204")
    void deleteBook_shouldDeleteAndReturn204() {
        willDoNothing().given(bookService).deleteBook(1L);

        given()
                .when().delete("/api/books/1")
                .then()
                .statusCode(204);
    }

    @Test
    @DisplayName("DELETE /api/books/{id} - Should return 404 when book not found")
    void deleteBook_shouldReturn404WhenBookNotFound() {
        willThrow(new NotFoundException("Book not found with id: 999")).given(bookService).deleteBook(999L);

        given()
                .when().delete("/api/books/999")
                .then()
                .statusCode(404);
    }
}
