package io.dlrwee.trackfit;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class AuthApiIntegrationTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:17");

    private static final Duration TIMEOUT = Duration.ofSeconds(15);
    private static final String PASSWORD = "password123";

    @LocalServerPort
    private int port;

    @Autowired
    private ObjectMapper objectMapper;

    private String baseUrl;

    @BeforeEach
    void setUp() {
        baseUrl = "http://localhost:" + port + "/api/v1";
    }

    @Test
    void anonymousRequestsAreRejected() throws Exception {
        assertThat(get(newClient(), "/target-muscles").statusCode()).isEqualTo(401);
    }

    @Test
    void registrationLoginAndAccountChangeWork() throws Exception {
        HttpClient client = newClient();
        String username = uniqueUsername();

        assertThat(register(client, username, PASSWORD).statusCode()).isEqualTo(201);
        assertThat(login(client, username, PASSWORD, false).statusCode()).isEqualTo(204);

        HttpResponse<String> me = get(client, "/auth/me");
        assertThat(me.statusCode()).isEqualTo(200);
        assertThat(json(me).get("username").asText()).isEqualTo(username);

        String newUsername = username + "x";
        HttpResponse<String> updated = sendJson(client, "PUT", "/auth/account", Map.of(
                "currentPassword", PASSWORD,
                "newUsername", newUsername,
                "newPassword", "new-password123"
        ));
        assertThat(updated.statusCode()).isEqualTo(200);
        assertThat(json(updated).get("username").asText()).isEqualTo(newUsername);

        HttpClient freshClient = newClient();
        assertThat(login(freshClient, username, PASSWORD, false).statusCode()).isEqualTo(401);
        assertThat(login(freshClient, newUsername, "new-password123", false).statusCode()).isEqualTo(204);
    }

    @Test
    void accountChangeRequiresCurrentPassword() throws Exception {
        HttpClient client = newClient();
        String username = uniqueUsername();
        register(client, username, PASSWORD);
        login(client, username, PASSWORD, false);

        HttpResponse<String> updated = sendJson(client, "PUT", "/auth/account", Map.of(
                "currentPassword", "wrong-password",
                "newPassword", "another-password123"
        ));

        assertThat(updated.statusCode()).isEqualTo(400);
        assertThat(login(newClient(), username, "another-password123", false).statusCode()).isEqualTo(401);
    }

    @Test
    void dataIsScopedToItsOwner() throws Exception {
        HttpClient alice = newClient();
        String aliceName = uniqueUsername();
        register(alice, aliceName, PASSWORD);
        login(alice, aliceName, PASSWORD, false);

        HttpResponse<String> created = sendJson(alice, "POST", "/target-muscles", Map.of("title", "Chest"));
        assertThat(created.statusCode()).isEqualTo(201);
        String muscleId = json(created).get("id").asText();

        HttpClient bob = newClient();
        String bobName = uniqueUsername();
        register(bob, bobName, PASSWORD);
        login(bob, bobName, PASSWORD, false);

        assertThat(json(get(bob, "/target-muscles")).size()).isZero();
        assertThat(get(bob, "/target-muscles/" + muscleId).statusCode()).isEqualTo(404);
        assertThat(json(get(alice, "/target-muscles")).size()).isEqualTo(1);
    }

    @Test
    void stateChangingRequestsRequireCsrfToken() throws Exception {
        HttpClient client = newClient();
        String username = uniqueUsername();
        register(client, username, PASSWORD);
        login(client, username, PASSWORD, false);

        HttpResponse<String> rejected = client.send(HttpRequest.newBuilder(URI.create(baseUrl + "/target-muscles"))
                .timeout(TIMEOUT)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{\"title\":\"No token\"}"))
                .build(), HttpResponse.BodyHandlers.ofString());

        assertThat(rejected.statusCode()).isEqualTo(403);
        assertThat(sendJson(client, "POST", "/target-muscles", Map.of("title", "With token")).statusCode())
                .isEqualTo(201);
    }

    @Test
    void rememberMeRestoresAuthenticationWithoutSessionCookie() throws Exception {
        HttpClient client = newClient();
        String username = uniqueUsername();
        register(client, username, PASSWORD);
        assertThat(login(client, username, PASSWORD, true).statusCode()).isEqualTo(204);

        cookies(client).getCookieStore().getCookies().stream()
                .filter(cookie -> cookie.getName().equals("JSESSIONID"))
                .collect(Collectors.toList())
                .forEach(cookie -> cookies(client).getCookieStore()
                        .remove(URI.create("http://localhost:" + port + "/"), cookie));

        HttpResponse<String> me = get(client, "/auth/me");

        assertThat(me.statusCode()).isEqualTo(200);
        assertThat(json(me).get("username").asText()).isEqualTo(username);
    }

    private HttpClient newClient() {
        return HttpClient.newBuilder()
                .cookieHandler(new CookieManager())
                .connectTimeout(TIMEOUT)
                .build();
    }

    private CookieManager cookies(HttpClient client) {
        return (CookieManager) client.cookieHandler().orElseThrow();
    }

    private HttpResponse<String> register(HttpClient client, String username, String password) throws Exception {
        return sendJson(client, "POST", "/auth/register", Map.of(
                "username", username,
                "password", password
        ));
    }

    private HttpResponse<String> login(
            HttpClient client,
            String username,
            String password,
            boolean rememberMe
    ) throws Exception {
        String body = Map.of(
                        "username", username,
                        "password", password,
                        "remember-me", Boolean.toString(rememberMe)
                ).entrySet().stream()
                .map(entry -> encode(entry.getKey()) + "=" + encode(entry.getValue()))
                .collect(Collectors.joining("&"));

        return client.send(HttpRequest.newBuilder(URI.create(baseUrl + "/auth/login"))
                .timeout(TIMEOUT)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .header("X-XSRF-TOKEN", csrfToken(client))
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> get(HttpClient client, String path) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create(baseUrl + path))
                .timeout(TIMEOUT)
                .header("Accept", "application/json")
                .GET()
                .build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> sendJson(
            HttpClient client,
            String method,
            String path,
            Map<String, String> payload
    ) throws Exception {
        String body = objectMapper.writeValueAsString(payload);

        return client.send(HttpRequest.newBuilder(URI.create(baseUrl + path))
                .timeout(TIMEOUT)
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .header("X-XSRF-TOKEN", csrfToken(client))
                .method(method, HttpRequest.BodyPublishers.ofString(body))
                .build(), HttpResponse.BodyHandlers.ofString());
    }

    private String csrfToken(HttpClient client) throws Exception {
        HttpResponse<String> response = get(client, "/auth/csrf");
        assertThat(response.statusCode()).isEqualTo(200);
        return json(response).get("token").asText();
    }

    private JsonNode json(HttpResponse<String> response) throws Exception {
        return objectMapper.readTree(response.body());
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private static String uniqueUsername() {
        return "user" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }
}
