package io.github.mantasg6.mylo.domain.goal.progress;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.test.web.servlet.client.RestTestClient;

import io.github.mantasg6.mylo.core.BaseIT;
import io.github.mantasg6.mylo.domain.goal.GoalCreateRequest;
import io.github.mantasg6.mylo.domain.goal.GoalRepository;
import io.github.mantasg6.mylo.domain.goal.GoalResponse;
import io.github.mantasg6.mylo.domain.goal.TargetPeriod;

@AutoConfigureRestTestClient
public class ProgressTotalIT extends BaseIT {

    // Monday and Sunday of a week across a year end
    private static final LocalDate MONDAY = LocalDate.of(2024, 12, 30);
    private static final LocalDate SUNDAY = LocalDate.of(2025, 1, 5);

    @Autowired private RestTestClient restTestClient;
    @Autowired private GoalRepository goalRepository;

    private Long goalId;

    @BeforeEach
    void setUpWeeklyGoal() {
        GoalResponse goal = restTestClient.post().uri("/api/goals")
                .body(GoalCreateRequest.builder()
                        .name("Read")
                        .target(new BigDecimal("20"))
                        .targetUnit("pages")
                        .targetPeriod(TargetPeriod.WEEK)
                        .build())
                .exchange()
                .expectStatus().isCreated()
                .expectBody(GoalResponse.class)
                .returnResult()
                .getResponseBody();
        assertThat(goal.targetUnit()).isEqualTo("pages");
        assertThat(goal.targetPeriod()).isEqualTo(TargetPeriod.WEEK);
        goalId = goal.id();
    }

    @AfterEach
    void cleanUp() {
        goalRepository.deleteAll();
    }

    @Test
    void GET_total_shouldSumOnlyThatWeek_whenWeeklyGoal() {
        log(MONDAY.minusDays(1), "100");
        log(MONDAY, "3");
        log(MONDAY.plusDays(2), "4");
        log(SUNDAY, "0.5");
        log(SUNDAY.plusDays(1), "100");

        ProgressTotalResponse actual = total(MONDAY.plusDays(3));

        assertThat(actual.amount()).isEqualByComparingTo("7.5");
        assertThat(actual.from()).isEqualTo(MONDAY);
        assertThat(actual.to()).isEqualTo(SUNDAY);
    }

    @Test
    void GET_total_shouldSumAllProgress_whenPeriodChangedToLifetime() {
        log(LocalDate.of(2020, 1, 1), "3");
        log(MONDAY, "4");
        restTestClient.patch().uri("/api/goals/{id}", goalId)
                .body(Map.of("targetPeriod", "LIFETIME"))
                .exchange()
                .expectStatus().isOk();

        ProgressTotalResponse actual = total(MONDAY);

        assertThat(actual.amount()).isEqualByComparingTo("7");
        assertThat(actual.from()).isNull();
        assertThat(actual.to()).isNull();
    }

    @Test
    void GET_total_shouldReturnAmount0_whenNothingLogged() {
        assertThat(total(MONDAY).amount()).isEqualByComparingTo("0");
    }

    private void log(LocalDate date, String amount) {
        restTestClient.put().uri("/api/goals/{id}/progress/{date}", goalId, date)
                .body(Map.of("amount", new BigDecimal(amount)))
                .exchange()
                .expectStatus().isOk();
    }

    private ProgressTotalResponse total(LocalDate date) {
        return restTestClient.get().uri("/api/goals/{id}/progress/{date}/total", goalId, date)
                .exchange()
                .expectStatus().isOk()
                .expectBody(ProgressTotalResponse.class)
                .returnResult()
                .getResponseBody();
    }
}
