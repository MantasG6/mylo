package io.github.mantasg6.mylo.core.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;

import io.github.mantasg6.mylo.domain.goal.GoalController;
import io.github.mantasg6.mylo.domain.goal.GoalNotFoundException;
import io.github.mantasg6.mylo.domain.goal.GoalService;

@WebMvcTest(GoalController.class)
@AutoConfigureRestTestClient
class CorsConfigTest {

    private static final String ALLOWED_ORIGIN = "http://localhost:8081";
    private static final String SECOND_ALLOWED_ORIGIN = "https://mylo.example";
    private static final String OTHER_ORIGIN = "https://other.example";

    @Autowired
    private RestTestClient restTestClient;

    @MockitoBean
    private GoalService goalService;

    @Nested
    @TestPropertySource(properties = "mylo.cors.allowed-origins=" + ALLOWED_ORIGIN + ", " + SECOND_ALLOWED_ORIGIN)
    class WithAllowedOrigins {

        @Test
        void preflight_shouldReturnCorsHeaders_whenOriginAllowed() {
            for (String origin : List.of(ALLOWED_ORIGIN, SECOND_ALLOWED_ORIGIN)) {
                HttpHeaders headers = preflightPatch(origin)
                        .expectStatus().isOk()
                        .returnResult()
                        .getResponseHeaders();

                assertThat(headers.getAccessControlAllowOrigin()).isEqualTo(origin);
                assertThat(headers.getAccessControlAllowMethods()).containsExactlyInAnyOrder(
                        HttpMethod.GET, HttpMethod.POST, HttpMethod.PUT, HttpMethod.PATCH, HttpMethod.DELETE);
                assertThat(headers.getAccessControlAllowHeaders())
                        .containsExactlyInAnyOrder("Content-Type", "Authorization");
                assertThat(headers.getAccessControlMaxAge()).isEqualTo(3600);
                assertThat(headers.getAccessControlAllowCredentials()).isFalse();
            }
        }

        @Test
        void preflight_shouldReturnForbidden_whenOriginNotAllowed() {
            preflightPatch(OTHER_ORIGIN)
                    .expectStatus().isForbidden()
                    .expectHeader().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN);
        }

        @Test
        void GET_shouldReturnAllowOriginHeader_whenGoalNotFound() {
            when(goalService.getGoalById(1L)).thenThrow(new GoalNotFoundException(1L));

            restTestClient.get().uri("/api/goals/1")
                    .header(HttpHeaders.ORIGIN, ALLOWED_ORIGIN)
                    .exchange()
                    .expectStatus().isNotFound()
                    .expectHeader().valueEquals(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, ALLOWED_ORIGIN);
        }
    }

    @Nested
    class WithDefaultSetting {

        @Test
        void preflight_shouldReturnNoCorsHeaders() {
            HttpHeaders headers = preflightPatch(ALLOWED_ORIGIN)
                    .returnResult()
                    .getResponseHeaders();

            assertThat(headers.headerNames()).noneMatch(CorsConfigTest::isCorsHeader);
        }

        @Test
        void GET_shouldReturnNoCorsHeaders() {
            HttpHeaders headers = restTestClient.get().uri("/api/goals")
                    .header(HttpHeaders.ORIGIN, ALLOWED_ORIGIN)
                    .exchange()
                    .expectStatus().isOk()
                    .returnResult()
                    .getResponseHeaders();

            assertThat(headers.headerNames()).noneMatch(CorsConfigTest::isCorsHeader);
        }
    }

    @Test
    void constructor_shouldThrow_whenOriginIsWildcard() {
        List<String> origins = List.of(ALLOWED_ORIGIN, "*");

        assertThatThrownBy(() -> new CorsConfig(origins))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("mylo.cors.allowed-origins");
    }

    private RestTestClient.ResponseSpec preflightPatch(String origin) {
        return restTestClient.options().uri("/api/goals/1")
                .header(HttpHeaders.ORIGIN, origin)
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "PATCH")
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "Content-Type, Authorization")
                .exchange();
    }

    private static boolean isCorsHeader(String name) {
        return name.toLowerCase().startsWith("access-control-");
    }
}
