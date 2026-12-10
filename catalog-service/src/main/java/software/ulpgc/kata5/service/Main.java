package software.ulpgc.kata5.service;

import java.net.InetAddress;

public class Main {
    public static void main(String[] args) throws Exception {
        String nodeId = env("NODE_ID", "catalog-v1-1");
        String serviceName = env("SERVICE_NAME", "catalog-v1");
        String version = env("API_VERSION", "v1");
        int port = Integer.parseInt(env("PORT", "8080"));
        String address = InetAddress.getLocalHost().getHostAddress();

        new CatalogServer(port, version, nodeId, new BookCatalog()).start();

        ConsulRegistry consul = new ConsulRegistry(env("CONSUL_URL", "http://consul:8500"));
        consul.register(nodeId, serviceName, address, port);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> consul.deregister(nodeId)));

        System.out.printf("%s (%s) running on %s:%d%n", nodeId, serviceName, address, port);
    }

    private static String env(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value;
    }
}