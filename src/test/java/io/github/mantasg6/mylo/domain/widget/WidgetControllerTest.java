package io.github.mantasg6.mylo.domain.widget;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.net.URI;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;

import io.github.mantasg6.mylo.core.exception.ValidationProblemDetail;

/**
 * Widget API HTTP contract tests
 *
 */
@WebMvcTest(WidgetController.class)
@AutoConfigureRestTestClient
public class WidgetControllerTest {

    @Autowired
    private RestTestClient restTestClient;

    @MockitoBean
    private WidgetService widgetService;

    @Test
    void PATCH_shouldReturnBadRequest_whenTypeChanged() {
        WidgetRequest request = WidgetRequest.builder()
                .type(WidgetType.GOAL)
                .build();
        when(widgetService.updateWidget(1L, request)).thenThrow(new WidgetTypeChangeException());

        ValidationProblemDetail actual = restTestClient.patch().uri("/api/widgets/1")
                .body(request)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody(ValidationProblemDetail.class)
                .returnResult()
                .getResponseBody();

        assertThat(actual.getDetail()).isEqualTo("Validation failed");
        assertThat(actual.getInstance()).isEqualTo(URI.create("/api/widgets/1"));
        assertThat(actual.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(actual.getTitle()).isEqualTo(HttpStatus.BAD_REQUEST.getReasonPhrase());
        assertThat(actual.getErrors()).isEqualTo(Map.of("type", List.of("Widget type cannot be changed")));
    }

    @Test
    void PATCH_shouldReturnBadRequest_whenTypeUnknown() {
        ValidationProblemDetail actual = restTestClient.patch().uri("/api/widgets/1")
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"type\":\"HABIT\"}")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody(ValidationProblemDetail.class)
                .returnResult()
                .getResponseBody();

        assertThat(actual.getDetail()).isEqualTo("Invalid JSON request");
        assertThat(actual.getInstance()).isEqualTo(URI.create("/api/widgets/1"));
        assertThat(actual.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(actual.getTitle()).isEqualTo(HttpStatus.BAD_REQUEST.getReasonPhrase());
        assertThat(actual.getErrors()).isEqualTo(Map.of("type", List.of("must be a valid widgettype")));
        verifyNoInteractions(widgetService);
    }
}
