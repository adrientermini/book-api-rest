package com.book.controller;

import com.book.dto.AuthorDetailDto;
import com.book.dto.AuthorDto;
import com.book.dto.AuthorListDisplayDto;
import com.book.dto.BookAuthorDetailDto;
import com.book.service.AuthorService;
import com.book.utils.enums.CountryEnum;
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
class AuthorControllerTest {

    @InjectMock
    AuthorService authorService;

    @Test
    @DisplayName("GET /api/authors - Should return all authors")
    void getAllAuthors_shouldReturnAllAuthors() {
        AuthorListDisplayDto author = new AuthorListDisplayDto(1L, "Victor", "Hugo", LocalDate.of(1802, 2, 26), CountryEnum.FR);

        when(authorService.getAllAuthors()).thenReturn(List.of(author));

        given()
                .when().get("/api/authors")
                .then()
                .statusCode(200)
                .body("$.size()", is(1))
                .body("[0].id", is(1))
                .body("[0].firstName", is("Victor"))
                .body("[0].lastName", is("Hugo"))
                .body("[0].nationality", is("FR"));
    }

    @Test
    @DisplayName("GET /api/authors - Should return empty list")
    void getAllAuthors_shouldReturnEmptyList() {
        when(authorService.getAllAuthors()).thenReturn(List.of());

        given()
                .when().get("/api/authors")
                .then()
                .statusCode(200)
                .body("$.size()", is(0));
    }

    @Test
    @DisplayName("GET /api/authors/search - Should return authors matching filter")
    void searchByFilters_shouldReturnFilteredAuthors() {
        AuthorListDisplayDto author = new AuthorListDisplayDto(1L, "Victor", "Hugo", LocalDate.of(1802, 2, 26), CountryEnum.FR);

        when(authorService.searchByFilters(any())).thenReturn(List.of(author));

        given()
                .queryParam("name", "Hugo")
                .when().get("/api/authors/search")
                .then()
                .statusCode(200)
                .body("$.size()", is(1))
                .body("[0].lastName", is("Hugo"));
    }

    @Test
    @DisplayName("GET /api/authors/{id} - Should return author detail")
    void getAuthorById_shouldReturnAuthorDetail() {
        BookAuthorDetailDto book = new BookAuthorDetailDto(1L, "Les Misérables", GenreEnum.FICTION, LocalDate.of(1862, 1, 1), LanguageEnum.FR);
        AuthorDetailDto author = new AuthorDetailDto(1L, "Victor", "Hugo", LocalDate.of(1802, 2, 26), CountryEnum.FR, List.of(book));

        when(authorService.getAuthorById(1L)).thenReturn(author);

        given()
                .when().get("/api/authors/1")
                .then()
                .statusCode(200)
                .body("id", is(1))
                .body("firstName", is("Victor"))
                .body("lastName", is("Hugo"))
                .body("books.size()", is(1))
                .body("books[0].title", is("Les Misérables"));
    }

    @Test
    @DisplayName("GET /api/authors/{id} - Should return 404 when author not found")
    void getAuthorById_shouldReturn404WhenNotFound() {
        when(authorService.getAuthorById(999L)).thenThrow(new NotFoundException("Author not found with id: 999"));

        given()
                .when().get("/api/authors/999")
                .then()
                .statusCode(404);
    }

    @Test
    @DisplayName("POST /api/authors - Should create author and return 201")
    void createAuthor_shouldCreateAndReturn201() {
        when(authorService.createAuthor(any(AuthorDto.class))).thenReturn(1L);

        given()
                .contentType("application/json")
                .body("""
                        {
                            "firstName": "Victor",
                            "lastName": "Hugo",
                            "birthDate": "1802-02-26",
                            "nationality": "FR"
                        }
                        """)
                .when().post("/api/authors")
                .then()
                .statusCode(201)
                .header("Location", containsString("/api/authors/1"))
                .body(is("1"));
    }

    @Test
    @DisplayName("PUT /api/authors/{id} - Should update author and return 200")
    void updateAuthor_shouldUpdateAndReturn200() {
        when(authorService.updateAuthor(eq(1L), any(AuthorDto.class))).thenReturn(1L);

        given()
                .contentType("application/json")
                .body("""
                        {
                            "firstName": "Victor",
                            "lastName": "Hugo",
                            "birthDate": "1802-02-26",
                            "nationality": "FR"
                        }
                        """)
                .when().put("/api/authors/1")
                .then()
                .statusCode(200)
                .body(is("1"));
    }

    @Test
    @DisplayName("PUT /api/authors/{id} - Should return 404 when author not found")
    void updateAuthor_shouldReturn404WhenNotFound() {
        when(authorService.updateAuthor(eq(999L), any(AuthorDto.class)))
                .thenThrow(new NotFoundException("Author not found with id: 999"));

        given()
                .contentType("application/json")
                .body("""
                        {
                            "firstName": "Victor",
                            "lastName": "Hugo",
                            "birthDate": "1802-02-26",
                            "nationality": "FR"
                        }
                        """)
                .when().put("/api/authors/999")
                .then()
                .statusCode(404);
    }

    @Test
    @DisplayName("DELETE /api/authors/{id} - Should delete author and return 204")
    void deleteAuthor_shouldDeleteAndReturn204() {
        willDoNothing().given(authorService).deleteAuthor(1L);

        given()
                .when().delete("/api/authors/1")
                .then()
                .statusCode(204);
    }

    @Test
    @DisplayName("DELETE /api/authors/{id} - Should return 404 when author not found")
    void deleteAuthor_shouldReturn404WhenNotFound() {
        willThrow(new NotFoundException("Author not found with id: 999")).given(authorService).deleteAuthor(999L);

        given()
                .when().delete("/api/authors/999")
                .then()
                .statusCode(404);
    }
}
