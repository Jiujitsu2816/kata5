package software.ulpgc.kata5.service;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

public class CatalogServer {
    private final Gson gson = new Gson();
    private final HttpServer server;
    private final String nodeId;

    private record BooksResponse(String version, List<Book> books) {}

    public CatalogServer(int port, String version, String nodeId, BookCatalog catalog) throws IOException {
        this.server = HttpServer.create(new InetSocketAddress(port), 0);
        this.nodeId = nodeId;
        server.createContext("/health", this::health);
        server.createContext("/api/" + version + "/books",
                ex -> send(ex, 200, new BooksResponse(version, catalog.books())));
        server.createContext("/", ex -> send(ex, 404, Map.of("error", "not found")));
    }

    public void start() {
        server.start();
    }

    public void stop() {
        server.stop(0);
    }

    public int port() {
        return server.getAddress().getPort();
    }

    // Consul calls /health?node=<id>. If another replica now has this IP, the id won't match.
    private void health(HttpExchange exchange) throws IOException {
        String query = exchange.getRequestURI().getQuery();
        boolean isMe = query == null || query.equals("node=" + nodeId);
        send(exchange, isMe ? 200 : 503, Map.of("status", isMe ? "UP" : "WRONG NODE"));
    }

    private void send(HttpExchange exchange, int status, Object body) throws IOException {
        byte[] bytes = gson.toJson(body).getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.getResponseHeaders().set("X-Node", nodeId);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }
}