package io.github.mantasg6.mylo.domain.goal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.EntityExchangeResult;
import org.springframework.test.web.servlet.client.RestTestClient;

import io.github.mantasg6.mylo.core.exception.ValidationProblemDetail;

@WebMvcTest(GoalController.class)
@AutoConfigureRestTestClient
public class GoalControllerTest {

    @Autowired
    private RestTestClient restTestClient;

    @MockitoBean
    private GoalService goalService;

    @Test
    void POST_shouldReturnCreated_whenValidRequest() {
        Long id = 1L;
        String name = "Goal #1";
        BigDecimal target = new BigDecimal("10.365");
        GoalCreateRequest request = GoalCreateRequest.builder()
                .name(name)
                .target(target)
                .build();
        GoalResponse expected = GoalResponse.builder()
                .id(id)
                .name(name)
                .target(target)
                .build();
        when(goalService.createGoal(request)).thenReturn(expected);

        EntityExchangeResult<GoalResponse> result = restTestClient.post().uri("/api/goals")
                .body(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(GoalResponse.class)
                .returnResult();
        URI location = result.getResponseHeaders().getLocation();
        GoalResponse actual = result.getResponseBody();

        assertThat(location.getPath()).isEqualTo("/api/goals/1");
        assertThat(actual.id()).isEqualTo(id);
        assertThat(actual.name()).isEqualTo(name);
        assertThat(actual.target()).isEqualTo(target);
    }

    @Test
    void POST_shouldReturnBadRequest_whenNameLongerThan25Characters() {
        GoalCreateRequest invalidRequest = GoalCreateRequest.builder()
                .name("Goal that has a name longer than 25 characters")
                .build();
        
        ValidationProblemDetail actual = restTestClient.post().uri("/api/goals")
                .body(invalidRequest)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody(ValidationProblemDetail.class)
                .returnResult()
                .getResponseBody();

        assertThat(actual.getDetail()).isEqualTo("Validation failed");
        assertThat(actual.getInstance()).isEqualTo(URI.create("/api/goals"));
        assertThat(actual.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(actual.getTitle()).isEqualTo(HttpStatus.BAD_REQUEST.getReasonPhrase());
        assertThat(actual.getErrors().get("name")).contains("Goal name must be 1-25 characters");
    }

    @Test
    void POST_shouldReturnBadRequest_whenNameEmpty() {
        GoalCreateRequest invalidRequest = GoalCreateRequest.builder()
                .name("")
                .build();

        ValidationProblemDetail actual = restTestClient.post().uri("/api/goals")
                .body(invalidRequest)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody(ValidationProblemDetail.class)
                .returnResult()
                .getResponseBody();

        assertThat(actual.getDetail()).isEqualTo("Validation failed");
        assertThat(actual.getInstance()).isEqualTo(URI.create("/api/goals"));
        assertThat(actual.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(actual.getTitle()).isEqualTo(HttpStatus.BAD_REQUEST.getReasonPhrase());
        assertThat(actual.getErrors().get("name")).contains("Goal name must be 1-25 characters");
    }

    @Test
    void POST_shouldReturnBadRequest_whenNameNull() {
        GoalCreateRequest invalidRequest = GoalCreateRequest.builder().build();

        ValidationProblemDetail actual = restTestClient.post().uri("/api/goals")
                .body(invalidRequest)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody(ValidationProblemDetail.class)
                .returnResult()
                .getResponseBody();

        assertThat(actual.getDetail()).isEqualTo("Validation failed");
        assertThat(actual.getInstance()).isEqualTo(URI.create("/api/goals"));
        assertThat(actual.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(actual.getTitle()).isEqualTo(HttpStatus.BAD_REQUEST.getReasonPhrase());
        assertThat(actual.getErrors().get("name")).contains("Goal must have a name");
    }

    @Test
    void POST_shouldReturnBadRequest_whenTargetNull() {
        GoalCreateRequest invalidRequest = GoalCreateRequest.builder().build();

        ValidationProblemDetail actual = restTestClient.post().uri("/api/goals")
                .body(invalidRequest)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody(ValidationProblemDetail.class)
                .returnResult()
                .getResponseBody();

        assertThat(actual.getDetail()).isEqualTo("Validation failed");
        assertThat(actual.getInstance()).isEqualTo(URI.create("/api/goals"));
        assertThat(actual.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(actual.getTitle()).isEqualTo(HttpStatus.BAD_REQUEST.getReasonPhrase());
        assertThat(actual.getErrors().get("target")).contains("Goal must have a numerical target");
    }

    @Test
    void POST_shouldReturnBadRequest_whenTargetTooBig() {
        GoalCreateRequest invalidRequest = GoalCreateRequest.builder()
                .target(new BigDecimal("1000000000"))
                .build();

        ValidationProblemDetail actual = restTestClient.post().uri("/api/goals")
                .body(invalidRequest)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody(ValidationProblemDetail.class)
                .returnResult()
                .getResponseBody();

        assertThat(actual.getDetail()).isEqualTo("Validation failed");
        assertThat(actual.getInstance()).isEqualTo(URI.create("/api/goals"));
        assertThat(actual.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(actual.getTitle()).isEqualTo(HttpStatus.BAD_REQUEST.getReasonPhrase());
        assertThat(actual.getErrors().get("target"))
                .contains("Target must be up to 1 billion with 3 decimal places at most");
    }


    @Test
    void POST_shouldReturnBadRequest_whenTargetNegative() {
        GoalCreateRequest invalidRequest = GoalCreateRequest.builder()
                .name("Goal #1")
                .target(new BigDecimal("-0.001"))
                .build();

        ValidationProblemDetail actual = restTestClient.post()
                .uri("/api/goals")
                .body(invalidRequest)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody(ValidationProblemDetail.class)
                .returnResult()
                .getResponseBody();

        assertThat(actual.getDetail()).isEqualTo("Validation failed");
        assertThat(actual.getInstance()).isEqualTo(URI.create("/api/goals"));
        assertThat(actual.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(actual.getTitle()).isEqualTo(HttpStatus.BAD_REQUEST.getReasonPhrase());
        assertThat(actual.getErrors().get("target")).contains("Target cannot be negative");
    }

    @Test
    void POST_shouldReturnCreated_whenTargetZero() {
        GoalCreateRequest request = GoalCreateRequest.builder()
                .name("Goal #1")
                .target(BigDecimal.ZERO)
                .build();
        GoalResponse expected = GoalResponse.builder()
                .id(1L)
                .name("Goal #1")
                .target(BigDecimal.ZERO)
                .build();
        when(goalService.createGoal(request)).thenReturn(expected);

        GoalResponse actual = restTestClient.post().uri("/api/goals")
                .body(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(GoalResponse.class)
                .returnResult()
                .getResponseBody();

        assertThat(actual.target()).isEqualTo(BigDecimal.ZERO);
    }

    @Test
    void POST_shouldPassUnitAndPeriod_whenGiven() {
        GoalCreateRequest request = GoalCreateRequest.builder()
                .name("Read")
                .target(new BigDecimal("20"))
                .targetUnit(TargetUnit.PAGES)
                .targetPeriod(TargetPeriod.WEEK)
                .build();
        GoalResponse expected = GoalResponse.builder()
                .id(1L)
                .name("Read")
                .target(new BigDecimal("20"))
                .targetUnit(TargetUnit.PAGES)
                .targetPeriod(TargetPeriod.WEEK)
                .build();
        when(goalService.createGoal(request)).thenReturn(expected);

        GoalResponse actual = restTestClient.post().uri("/api/goals")
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {"name":"Read","target":20,"targetUnit":"PAGES","targetPeriod":"WEEK"}""")
                .exchange()
                .expectStatus().isCreated()
                .expectBody(GoalResponse.class)
                .returnResult()
                .getResponseBody();

        assertThat(actual).isEqualTo(expected);
    }

    @ParameterizedTest
    @ValueSource(strings = { "pages", "eur", "" })
    void POST_shouldReturnBadRequest_whenUnitUnknown(String unit) {
        ValidationProblemDetail actual = restTestClient.post().uri("/api/goals")
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"name\":\"Read\",\"target\":20,\"targetUnit\":\"" + unit + "\"}")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody(ValidationProblemDetail.class)
                .returnResult()
                .getResponseBody();

        assertThat(actual.getDetail()).isEqualTo("Invalid JSON request");
        assertThat(actual.getErrors())
                .isEqualTo(Map.of("targetUnit", List.of("must be a valid targetunit")));
    }

    @ParameterizedTest
    @ValueSource(strings = { "FORTNIGHT", "week", "" })
    void POST_shouldReturnBadRequest_whenPeriodUnknown(String period) {
        ValidationProblemDetail actual = restTestClient.post().uri("/api/goals")
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"name\":\"Read\",\"target\":20,\"targetPeriod\":\"" + period + "\"}")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody(ValidationProblemDetail.class)
                .returnResult()
                .getResponseBody();

        assertThat(actual.getDetail()).isEqualTo("Invalid JSON request");
        assertThat(actual.getErrors())
                .isEqualTo(Map.of("targetPeriod", List.of("must be a valid targetperiod")));
    }

    @Test
    void PATCH_shouldReturnBadRequest_whenTargetNegative() {
        GoalUpdateRequest invalidRequest = GoalUpdateRequest.builder()
                .target(new BigDecimal("-0.001"))
                .build();

        ValidationProblemDetail actual = restTestClient.patch()
                .uri("/api/goals/1")
                .body(invalidRequest)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody(ValidationProblemDetail.class)
                .returnResult()
                .getResponseBody();

        assertThat(actual.getDetail()).isEqualTo("Validation failed");
        assertThat(actual.getInstance()).isEqualTo(URI.create("/api/goals/1"));
        assertThat(actual.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(actual.getTitle()).isEqualTo(HttpStatus.BAD_REQUEST.getReasonPhrase());
        assertThat(actual.getErrors().get("target")).contains("Target cannot be negative");
    }

    @Test
    void PATCH_shouldReturnOk_whenTargetZero() {
        GoalUpdateRequest request = GoalUpdateRequest.builder()
                .target(BigDecimal.ZERO)
                .build();
        GoalResponse expected = GoalResponse.builder()
                .id(1L)
                .name("Goal #1")
                .target(BigDecimal.ZERO)
                .build();
        when(goalService.updateGoal(1L, request)).thenReturn(expected);

        GoalResponse actual = restTestClient.patch().uri("/api/goals/1")
                .body(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody(GoalResponse.class)
                .returnResult()
                .getResponseBody();

        assertThat(actual.target()).isEqualTo(BigDecimal.ZERO);
    }

    @Test
    void PATCH_shouldPassOnlyTarget_whenOtherFieldsOmitted() {
        GoalUpdateRequest request = GoalUpdateRequest.builder()
                .target(new BigDecimal("7.5"))
                .build();
        GoalResponse expected = GoalResponse.builder()
                .id(1L)
                .name("Goal #1")
                .target(new BigDecimal("7.5"))
                .build();
        when(goalService.updateGoal(1L, request)).thenReturn(expected);

        GoalResponse actual = restTestClient.patch().uri("/api/goals/1")
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"target\":7.5}")
                .exchange()
                .expectStatus().isOk()
                .expectBody(GoalResponse.class)
                .returnResult()
                .getResponseBody();

        assertThat(actual).isEqualTo(expected);
    }

    @Test
    void PATCH_shouldPassUnitNone_whenClearingUnit() {
        GoalUpdateRequest request = GoalUpdateRequest.builder().targetUnit(TargetUnit.NONE).build();
        GoalResponse expected = GoalResponse.builder()
                .id(1L)
                .targetUnit(TargetUnit.NONE)
                .targetPeriod(TargetPeriod.WEEK)
                .build();
        when(goalService.updateGoal(1L, request)).thenReturn(expected);

        restTestClient.patch().uri("/api/goals/1")
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"targetUnit\":\"NONE\"}")
                .exchange()
                .expectStatus().isOk()
                .expectBody(GoalResponse.class)
                .isEqualTo(expected);
    }

    @Test
    void PATCH_shouldPassPeriodNone_whenClearingPeriod() {
        GoalUpdateRequest request = GoalUpdateRequest.builder().targetPeriod(TargetPeriod.NONE).build();
        GoalResponse expected = GoalResponse.builder()
                .id(1L)
                .targetUnit(TargetUnit.PAGES)
                .targetPeriod(TargetPeriod.NONE)
                .build();
        when(goalService.updateGoal(1L, request)).thenReturn(expected);

        restTestClient.patch().uri("/api/goals/1")
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"targetPeriod\":\"NONE\"}")
                .exchange()
                .expectStatus().isOk()
                .expectBody(GoalResponse.class)
                .isEqualTo(expected);
    }

    @ParameterizedTest
    @ValueSource(strings = { "pages", "eur", "" })
    void PATCH_shouldReturnBadRequest_whenUnitUnknown(String unit) {
        ValidationProblemDetail actual = restTestClient.patch().uri("/api/goals/1")
                .contentType(MediaType.APPLICATION_JSON)
                .body("{\"targetUnit\":\"" + unit + "\"}")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody(ValidationProblemDetail.class)
                .returnResult()
                .getResponseBody();

        assertThat(actual.getDetail()).isEqualTo("Invalid JSON request");
        assertThat(actual.getErrors())
                .isEqualTo(Map.of("targetUnit", List.of("must be a valid targetunit")));
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "Goal that has a name longer than 25 characters" })
    void PATCH_shouldReturnBadRequest_whenNameLengthInvalid(String name) {
        GoalUpdateRequest invalidRequest = GoalUpdateRequest.builder()
                .name(name)
                .build();

        ValidationProblemDetail actual = restTestClient.patch().uri("/api/goals/1")
                .body(invalidRequest)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody(ValidationProblemDetail.class)
                .returnResult()
                .getResponseBody();

        assertThat(actual.getErrors())
                .isEqualTo(Map.of("name", List.of("Goal name must be 1-25 characters")));
    }

    @ParameterizedTest
    @ValueSource(strings = { "1000000000", "1.3183" })
    void PATCH_shouldReturnBadRequest_whenTargetHasTooManyDigits(BigDecimal target) {
        GoalUpdateRequest invalidRequest = GoalUpdateRequest.builder()
                .target(target)
                .build();

        ValidationProblemDetail actual = restTestClient.patch().uri("/api/goals/1")
                .body(invalidRequest)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody(ValidationProblemDetail.class)
                .returnResult()
                .getResponseBody();

        assertThat(actual.getErrors()).isEqualTo(
                Map.of("target", List.of("Target must be up to 1 billion with 3 decimal places at most")));
    }

    @Test
    void POST_shouldReturnBadRequest_whenTargetMoreThan3DecimalPlaces() {
        GoalCreateRequest invalidRequest = GoalCreateRequest.builder()
                .target(new BigDecimal("1.3183"))
                .build();

        ValidationProblemDetail actual = restTestClient.post().uri("/api/goals")
                .body(invalidRequest)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody(ValidationProblemDetail.class)
                .returnResult()
                .getResponseBody();

        assertThat(actual.getDetail()).isEqualTo("Validation failed");
        assertThat(actual.getInstance()).isEqualTo(URI.create("/api/goals"));
        assertThat(actual.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(actual.getTitle()).isEqualTo(HttpStatus.BAD_REQUEST.getReasonPhrase());
        assertThat(actual.getErrors().get("target"))
                .contains("Target must be up to 1 billion with 3 decimal places at most");
    }


    @Test
    void POST_shouldReturnCreated_whenTargetAlmostTooBig() {
        Long id = 1L;
        String name = "Goal #1";
        BigDecimal target = new BigDecimal("999999999.99");
        GoalCreateRequest request = GoalCreateRequest.builder()
                .name(name)
                .target(target)
                .build();
        GoalResponse expected = GoalResponse.builder()
                .id(id)
                .name(name)
                .target(target)
                .build();
        when(goalService.createGoal(request)).thenReturn(expected);

        EntityExchangeResult<GoalResponse> result = restTestClient.post().uri("/api/goals")
                .body(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(GoalResponse.class)
                .returnResult();
        URI location = result.getResponseHeaders().getLocation();
        GoalResponse actual = result.getResponseBody();

        assertThat(location.getPath()).isEqualTo("/api/goals/1");
        assertThat(actual.id()).isEqualTo(id);
        assertThat(actual.name()).isEqualTo(name);
        assertThat(actual.target()).isEqualTo(target);
    }
}
