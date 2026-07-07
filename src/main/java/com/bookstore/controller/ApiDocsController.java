package com.bookstore.controller;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@Path("/")
public class ApiDocsController {
    @GET
    @Path("v3/api-docs")
    public Response getApiDocs() {
        return Response.ok(loadOpenApi(), "application/yaml").build();
    }

    @GET
    @Path("openapi.yaml")
    public Response getOpenApiYaml() {
        return Response.ok(loadOpenApi(), "application/yaml").build();
    }

    private String loadOpenApi() {
        try (InputStream stream = getClass().getResourceAsStream("/openapi.yaml")) {
            if (stream == null) {
                return "";
            }
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to load OpenAPI spec", exception);
        }
    }
}
