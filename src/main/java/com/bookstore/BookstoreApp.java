package com.bookstore;

import com.bookstore.api.GlobalExceptionMapper;
import com.bookstore.controller.ApiDocsController;
import com.bookstore.controller.BookController;
import jakarta.ws.rs.ApplicationPath;
import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.jsonb.JsonBindingFeature;
import org.glassfish.jersey.server.ResourceConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;

@ApplicationPath("/api")
public class BookstoreApp {
    private static final Logger LOGGER = LoggerFactory.getLogger(BookstoreApp.class);

    public static void main(String[] args) {
        String port = System.getenv().getOrDefault("PORT", "8080");
        String basePath = System.getenv().getOrDefault("BASE_PATH", "/api");
        String base = "http://0.0.0.0:" + port + basePath + "/";

        ResourceConfig resourceConfig = new ResourceConfig()
                .register(JsonBindingFeature.class)
                .register(BookController.class)
                .register(ApiDocsController.class)
                .register(GlobalExceptionMapper.class);

        try {
            HttpServer server = GrizzlyHttpServerFactory.createHttpServer(URI.create(base), resourceConfig);
            LOGGER.info("Bookstore API started at {}", base);
            Runtime.getRuntime().addShutdownHook(new Thread(server::shutdownNow));
        } catch (Exception exception) {
            LOGGER.error("Unable to start bookstore API", exception);
            throw new RuntimeException("Unable to start bookstore API", exception);
        }
    }
}
