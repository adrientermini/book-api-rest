package com.book.controller;

import com.book.dto.BookDto;
import com.book.dto.BookFilter;
import com.book.dto.BookListDisplayDto;
import com.book.service.BookService;
import io.quarkus.security.Authenticated;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.net.URI;
import java.util.List;

@Path("/api/books")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated
@Tag(name = "Book", description = "Operations related to books")
public class BookController {

    @Inject
    BookService bookService;

    @GET
    @Operation(summary = "Get all books")
    public Response getAllBooks() {
        List<BookListDisplayDto> book = bookService.getAllBooks();
        return Response.ok(book).build();
    }

    @GET
    @Path("/search")
    @Operation(summary = "Search books with filters")
    public Response searchByFilters(@BeanParam BookFilter filter) {
        List<BookListDisplayDto> books = bookService.searchByFilters(filter);
        return Response.ok(books).build();
    }

    @POST
    @RolesAllowed("admin")
    @Operation(summary = "Create a new book")
    public Response createBook(BookDto createDto) {
        Long createdId = bookService.createBook(createDto);
        return Response.created(URI.create("/api/books/" + createdId))
                .entity(createdId)
                .build();
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed("admin")
    @Operation(summary = "Update an existing book")
    public Response updateBook(@PathParam("id") Long id, BookDto updateDto) {
        Long updatedId = bookService.updateBook(id, updateDto);
        return Response.ok(updatedId).build();
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed("admin")
    @Operation(summary = "Delete a book")
    public Response deleteBook(@PathParam("id") Long id) {
        bookService.deleteBook(id);
        return Response.noContent().build();
    }
}
