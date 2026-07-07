package com.bookstore.api;

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;

public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {
    @Override
    public Response toResponse(Throwable exception) {
        int status = Response.Status.INTERNAL_SERVER_ERROR.getStatusCode();
        String title = "Internal Server Error";
        if (exception instanceof BadRequestException) {
            status = Response.Status.BAD_REQUEST.getStatusCode();
            title = "Bad Request";
        } else if (exception instanceof NotFoundException) {
            status = Response.Status.NOT_FOUND.getStatusCode();
            title = "Not Found";
        }

        ProblemDetails problemDetails = new ProblemDetails(
                "about:blank",
                title,
                status,
                exception.getMessage() != null ? exception.getMessage() : title,
                "/api"
        );

        return Response.status(status)
                .type("application/problem+json")
                .entity(problemDetails)
                .build();
    }
}
