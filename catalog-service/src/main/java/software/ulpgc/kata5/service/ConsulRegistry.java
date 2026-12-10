package software.ulpgc.kata5.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class ConsulRegistry {
    private final HttpClient http = HttpClient.newHttpClient();
    private final String consulUrl;

    public ConsulRegistry(String consulUrl) {
        this.consulUrl = consulUrl;
    }

    public void register(String id, String name, String address, int port) throws Exception {
        String body = """
                {"ID":"%s","Name":"%s","Address":"%s","Port":%d,
                 "Check":{"HTTP":"http://%s:%d/health?node=%s","Interval":"2s","Timeout":"1s",
                          "DeregisterCriticalServiceAfter":"30s"}}
                """.formatted(id, name, address, port, address, port, id);
        for (int attempt = 1; ; attempt++) {
            try {
                put("/v1/agent/service/register", body);
                return;
            } catch (Exception e) {
                if (attempt == 10) throw e;
                Thread.sleep(1000); // Consul may still be starting
            }
        }
    }

    public void deregister(String id) {
        try {
            put("/v1/agent/service/deregister/" + id, "");
        } catch (Exception e) {
            System.err.println("Could not deregister " + id + ": " + e.getMessage());
        }
    }

    private void put(String path, String body) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(consulUrl + path))
                .timeout(Duration.ofSeconds(3))
                .PUT(HttpRequest.BodyPublishers.ofString(body))
                .build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) throw new IllegalStateException(response.body());
    }
}