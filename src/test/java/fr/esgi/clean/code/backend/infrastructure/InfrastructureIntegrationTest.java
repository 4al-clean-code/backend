package fr.esgi.clean.code.backend.infrastructure;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InfrastructureIntegrationTest {

    private static final Pattern CARD_ID = Pattern.compile("\\\"id\\\":\\\"([0-9a-fA-F-]{36})\\\"");

    @TempDir
    Path tempDir;

    @Test
    void persistsTheCompleteReviewFlowAcrossAnApplicationRestart() throws Exception {
        Path database = tempDir.resolve("database").resolve("integration.sqlite");
        HttpClient client = HttpClient.newHttpClient();
        String cardId;

        try (ConfigurableApplicationContext context = start(database)) {
            int port = Integer.parseInt(context.getEnvironment().getProperty("local.server.port"));
            HttpResponse<String> apiDocs = send(client, port, "GET", "/v3/api-docs", null);
            assertEquals(200, apiDocs.statusCode());
            assertTrue(apiDocs.body().contains("\"operationId\":\"getMetrics\""));
            assertTrue(apiDocs.body().contains("\"operationId\":\"getCards\""));
            assertTrue(apiDocs.body().contains("\"operationId\":\"createCard\""));
            assertTrue(apiDocs.body().contains("\"operationId\":\"startReviewSession\""));
            assertTrue(apiDocs.body().contains("\"operationId\":\"evaluateMeasure\""));
            assertTrue(apiDocs.body().contains("\"operationId\":\"reviewCard\""));

            HttpResponse<String> created = send(client, port, "POST", "/cards",
                    "{\"module\":\"src/main\",\"metric\":\"TEST_COVERAGE\",\"threshold\":80,\"tags\":[\"backend\"]}");
            assertEquals(201, created.statusCode());
            cardId = extractCardId(created.body());

            HttpResponse<String> session = send(client, port, "POST", "/review-sessions",
                    "{\"date\":\"2026-12-08\"}");
            assertEquals(201, session.statusCode());
            assertTrue(session.body().contains(cardId));

            HttpResponse<String> evaluation = send(client, port, "POST", "/cards/" + cardId + "/evaluation",
                    "{\"measuredValue\":85}");
            assertEquals(200, evaluation.statusCode());
            assertTrue(evaluation.body().contains("\"conformity\":\"CONFORM\""));

            HttpResponse<String> review = send(client, port, "PATCH", "/cards/" + cardId + "/review",
                    "{\"measuredValue\":85}");
            assertEquals(200, review.statusCode());
            assertTrue(review.body().contains("\"level\":\"LEVEL_2\""));
        }

        try (ConfigurableApplicationContext context = start(database)) {
            int port = Integer.parseInt(context.getEnvironment().getProperty("local.server.port"));
            HttpResponse<String> cards = send(client, port, "GET", "/cards", null);
            assertEquals(200, cards.statusCode());
            assertTrue(cards.body().contains("\"id\":\"" + cardId + "\""));
            assertTrue(cards.body().contains("\"level\":\"LEVEL_2\""));
            assertTrue(cards.body().contains("\"lastReviewDate\":\"2026-12-08\""));
        }
    }

    private ConfigurableApplicationContext start(Path database) {
        return new SpringApplicationBuilder(Application.class)
                .web(WebApplicationType.SERVLET)
                .run("--DB_PATH=" + database, "--server.port=0");
    }

    private HttpResponse<String> send(HttpClient client, int port, String method, String path, String body)
            throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
        if (body == null) {
            request.method(method, HttpRequest.BodyPublishers.noBody());
        } else {
            request.header("Content-Type", "application/json");
            request.method(method, HttpRequest.BodyPublishers.ofString(body));
        }
        return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    private String extractCardId(String responseBody) {
        Matcher matcher = CARD_ID.matcher(responseBody);
        if (!matcher.find()) {
            throw new AssertionError("Create-card response did not contain a UUID id");
        }
        return matcher.group(1);
    }
}
