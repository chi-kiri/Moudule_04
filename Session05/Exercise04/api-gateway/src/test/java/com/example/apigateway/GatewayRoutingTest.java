package com.example.apigateway;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(OutputCaptureExtension.class)
@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = {"eureka.client.enabled=false", "spring.cloud.loadbalancer.cache.enabled=false"}
)
class GatewayRoutingTest {
    private static final AtomicReference<String> receivedPath = new AtomicReference<>();
    private static final HttpServer customerServer = startCustomerServer();

    @LocalServerPort
    private int gatewayPort;

    @DynamicPropertySource
    static void upstream(DynamicPropertyRegistry registry) {
        registry.add("spring.cloud.discovery.client.simple.instances.customer-service[0].uri",
            () -> "http://localhost:" + customerServer.getAddress().getPort());
    }

    private static HttpServer startCustomerServer() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
            server.createContext("/api/v1/customers/", exchange -> {
                receivedPath.set(exchange.getRequestURI().toString());
                byte[] body = "{\"id\":1,\"fullName\":\"Nguyen Van A\",\"email\":\"a@example.com\"}"
                    .getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                int status = exchange.getRequestURI().getPath().endsWith("/99") ? 400 : 200;
                exchange.sendResponseHeaders(status, body.length);
                try (var output = exchange.getResponseBody()) {
                    output.write(body);
                }
            });
            server.start();
            return server;
        } catch (IOException ex) {
            throw new IllegalStateException(ex);
        }
    }

    @AfterAll
    static void stopUpstream() {
        customerServer.stop(0);
    }

    @Test
    void logsPathAndForwardsCustomerRequest(CapturedOutput output) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(
            URI.create("http://localhost:" + gatewayPort + "/api/v1/customers/1?source=test"))
            .GET().build();
        HttpResponse<String> response = HttpClient.newHttpClient()
            .send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(200, response.statusCode());
        assertEquals("Api-Gateway-System", response.headers().firstValue("X-System-Name").orElseThrow());
        assertTrue(output.getOut().contains("Incoming request to: /api/v1/customers/1"));
        assertEquals("/api/v1/customers/1?source=test", receivedPath.get());
        assertEquals("{\"id\":1,\"fullName\":\"Nguyen Van A\",\"email\":\"a@example.com\"}", response.body());
    }

    @Test
    void errorResponseAlsoHasSystemHeader() throws Exception {
        HttpRequest request = HttpRequest.newBuilder(
            URI.create("http://localhost:" + gatewayPort + "/api/v1/customers/99"))
            .GET().build();
        HttpResponse<String> response = HttpClient.newHttpClient()
            .send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(400, response.statusCode());
        assertEquals("Api-Gateway-System", response.headers().firstValue("X-System-Name").orElseThrow());
    }

}
