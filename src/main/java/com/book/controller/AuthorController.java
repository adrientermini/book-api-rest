package com.book.controller;

import com.book.dto.AuthorDetailDto;
import com.book.dto.AuthorDto;
import com.book.dto.AuthorFilter;
import com.book.dto.AuthorListDisplayDto;
import com.book.service.AuthorService;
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

@Path("/api/authors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated
@Tag(name = "Author", description = "Operations related to authors")
public class AuthorController {

    @Inject
    AuthorService authorService;

    @GET
    @Operation(summary = "Get all authors")
    public Response getAllAuthors() {
        List<AuthorListDisplayDto> authors = authorService.getAllAuthors();
        return Response.ok(authors).build();
    }

    @GET
    @Path("/search")
    @Operation(summary = "Search authors with filters")
    public Response searchByFilters(@BeanParam AuthorFilter filter) {
        List<AuthorListDisplayDto> authors = authorService.searchByFilters(filter);
        return Response.ok(authors).build();
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Get author by ID")
    public Response getAuthorById(@PathParam("id") Long id) {
        AuthorDetailDto author = authorService.getAuthorById(id);
        return Response.ok(author).build();
    }

    @POST
    @RolesAllowed("admin")
    @Operation(summary = "Create a new author")
    public Response createAuthor(AuthorDto createDto) {
        Long createdId = authorService.createAuthor(createDto);
        return Response.created(URI.create("/api/authors/" + createdId))
                .entity(createdId)
                .build();
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed("admin")
    @Operation(summary = "Update an existing author")
    public Response updateAuthor(@PathParam("id") Long id, AuthorDto updateDto) {
        Long updatedId = authorService.updateAuthor(id, updateDto);
        return Response.ok(updatedId).build();
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed("admin")
    @Operation(summary = "Delete an author")
    public Response deleteAuthor(@PathParam("id") Long id) {
        authorService.deleteAuthor(id);
        return Response.noContent().build();
    }
}
