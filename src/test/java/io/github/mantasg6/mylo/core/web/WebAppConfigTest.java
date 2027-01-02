package io.github.mantasg6.mylo.core.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * Runs on a real server because Tomcat itself rejects some paths, and sends requests as plain text because
 * Java's HTTP clients refuse or encode the square brackets that browsers send as they are.
 * Serves the page in {@code src/test/resources/web-app}, so it needs no npm build.
 *
 */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, properties = {
    "spring.datasource.url=jdbc:h2:mem:webapp;DB_CLOSE_DELAY=-1",
    "spring.jpa.show-sql=false",
    "spring.web.resources.static-locations=classpath:/web-app/"
})
class WebAppConfigTest {

    private static final String PAGE = "Web app for tests";

    @LocalServerPort
    private int port;

    @ParameterizedTest
    @ValueSource(strings = {"/", "/goals", "/w/1", "/w/1?from=goals", "/w/not-a-number"})
    void GET_shouldReturnPage_whenPathIsAppRoute(String path) throws IOException {
        assertThat(get(path)).startsWith("HTTP/1.1 200").contains("Content-Type: text/html").contains(PAGE);
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/nope", "/api/goals/1/nope", "/api/w/1", "/nope.js", "/_expo/nope.js", "/w", "/w/1/nope"})
    void GET_shouldReturnNotFound_whenPathIsUnknown(String path) throws IOException {
        assertThat(get(path)).startsWith("HTTP/1.1 404").doesNotContain(PAGE);
    }

    @Test
    void GET_shouldReturnFile_whenNameHasSquareBrackets() throws IOException {
        assertThat(get("/[id]-1a2b.js")).startsWith("HTTP/1.1 200").contains("Content-Type: text/javascript");
    }

    @Test
    void GET_shouldRedirectToSwaggerUi_whenPathIsDocs() throws IOException {
        assertThat(get("/docs")).startsWith("HTTP/1.1 302").contains("/swagger-ui/index.html");
        assertThat(get("/swagger-ui/index.html")).startsWith("HTTP/1.1 200").contains("Swagger UI");
    }

    private String get(String path) throws IOException {
        try (Socket socket = new Socket("localhost", port)) {
            String request = "GET " + path + " HTTP/1.1\r\nHost: localhost\r\nConnection: close\r\n\r\n";
            socket.getOutputStream().write(request.getBytes(StandardCharsets.US_ASCII));
            return new String(socket.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
