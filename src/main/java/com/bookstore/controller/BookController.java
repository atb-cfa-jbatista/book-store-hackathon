package com.bookstore.controller;

import com.bookstore.model.Book;
import com.bookstore.service.BookService;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/books")
@Produces(MediaType.APPLICATION_JSON)
public class BookController {
    private final BookService bookService;

    public BookController() {
        this(new BookService());
    }

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GET
    @Path("/health")
    public Response health() {
        return Response.ok().build();
    }

    @GET
    public Response listBooks(@QueryParam("category") String category) {
        return Response.ok(bookService.getBookList(category)).build();
    }

    @GET
    @Path("/single")
    public Response getBook(
            @QueryParam("id") String id,
            @QueryParam("name") String name,
            @QueryParam("author") String author) {
        return Response.ok(bookService.getBook(id, name, author)).build();
    }

    @PUT
    @Consumes(MediaType.APPLICATION_JSON)
    public Response updateBook(UpdateBookDTO request) {
        Book updated = bookService.updateBook(request);
        return Response.ok(updated).build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response createBook(CreateBookDTO request) {
        Book created = bookService.createBook(request);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }
}
