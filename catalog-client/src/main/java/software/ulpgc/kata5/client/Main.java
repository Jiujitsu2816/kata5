package software.ulpgc.kata5.client;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;
import java.util.TreeMap;

public class Main {
    private static final String[] ROUTES = {"/api/v1/books", "/api/v2/books"};

    public static void main(String[] args) throws Exception {
        String baseUrl = args.length > 0 ? args[0] : "http://localhost:8080";
        int requests = args.length > 1 ? Integer.parseInt(args[1]) : 10;

        HttpClient client = HttpClient.newHttpClient();
        for (String route : ROUTES) {
            Map<String, Integer> answersByNode = new TreeMap<>();
            for (int i = 0; i < requests; i++) {
                HttpResponse<String> response = client.send(
                        HttpRequest.newBuilder(URI.create(baseUrl + route)).GET().build(),
                        HttpResponse.BodyHandlers.ofString());
                String node = response.headers().firstValue("X-Node").orElse("HTTP " + response.statusCode());
                answersByNode.merge(node, 1, Integer::sum);
            }
            System.out.println("== " + route);
            answersByNode.forEach((node, count) -> System.out.printf("  %-14s %d requests%n", node, count));
        }
    }
}