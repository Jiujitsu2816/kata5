package software.ulpgc.kata5.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

class CatalogServerTest {
    private final HttpClient client = HttpClient.newHttpClient();
    private CatalogServer server;

    @BeforeEach
    void start() throws Exception {
        server = new CatalogServer(0, "v1", "test-node", new BookCatalog());
        server.start();
    }

    @AfterEach
    void stop() {
        server.stop();
    }

    private HttpResponse<String> get(String path) throws Exception {
        URI uri = URI.create("http://localhost:" + server.port() + path);
        return client.send(HttpRequest.newBuilder(uri).build(), HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void returnsBooksWithNodeHeader() throws Exception {
        HttpResponse<String> response = get("/api/v1/books");
        assertEquals(200, response.statusCode());
        assertEquals("test-node", response.headers().firstValue("X-Node").orElseThrow());
        assertTrue(response.body().contains("\"title\":\"Clean Code\""));
    }

    @Test
    void healthIsUpForItsOwnNode() throws Exception {
        assertEquals(200, get("/health?node=test-node").statusCode());
    }

    @Test
    void healthFailsForAnotherNode() throws Exception {
        assertEquals(503, get("/health?node=other-node").statusCode());
    }

    @Test
    void unknownRouteReturns404() throws Exception {
        assertEquals(404, get("/api/v2/books").statusCode());
    }
}