package software.ulpgc.kata5.client;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import java.util.TreeMap;

public class Main {
    private static final String[] ROUTES = {"/api/v1/books", "/api/v2/books"};

    public static void main(String[] args) {
        String baseUrl = args.length > 0 ? args[0] : "http://localhost:8080";
        int requests = args.length > 1 ? Integer.parseInt(args[1]) : 10;

        HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
        for (String route : ROUTES) {
            System.out.println("== " + route);
            Map<String, Integer> answersByNode = new TreeMap<>();
            for (int i = 1; i <= requests; i++) {
                String result = call(client, baseUrl + route);
                System.out.printf("  #%-2d %s%n", i, result);
                answersByNode.merge(result, 1, Integer::sum);
            }
            System.out.println("  summary: " + answersByNode);
        }
    }

    // Returns the replica that answered, or the error. One failed request does not stop the client.
    private static String call(HttpClient client, String url) {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(5)).build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            String node = response.headers().firstValue("X-Node").orElse("no X-Node");
            return response.statusCode() == 200 ? node : node + " (HTTP " + response.statusCode() + ")";
        } catch (Exception e) {
            return "ERROR " + e.getClass().getSimpleName();
        }
    }
}