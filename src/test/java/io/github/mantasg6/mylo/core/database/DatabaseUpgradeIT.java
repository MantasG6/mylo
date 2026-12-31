package io.github.mantasg6.mylo.core.database;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.MountableFile;


import io.github.mantasg6.mylo.domain.goal.GoalCreateRequest;
import io.github.mantasg6.mylo.domain.goal.GoalResponse;
import io.github.mantasg6.mylo.domain.goal.GoalService;
import io.github.mantasg6.mylo.domain.goal.TargetPeriod;
import io.github.mantasg6.mylo.domain.goal.TargetUnit;
import io.github.mantasg6.mylo.domain.goal.progress.ProgressId;
import io.github.mantasg6.mylo.domain.goal.progress.ProgressRequest;
import io.github.mantasg6.mylo.domain.goal.progress.ProgressService;

/**
 * Starts the application on a database created by an older version.
 * Does not extend BaseIT, because its container must hold the old tables before the application starts.
 *
 */
@SpringBootTest
public class DatabaseUpgradeIT {

    private static final Long OLD_GOAL_ID = 1L;
    private static final BigDecimal MAX_AMOUNT = new BigDecimal("999999999.999");

    @SuppressWarnings("resource")
    @ServiceConnection
    static final PostgreSQLContainer<?> container =
            new PostgreSQLContainer<>("postgres:15")
                    .withDatabaseName("mylo")
                    .withCopyFileToContainer(
                            MountableFile.forClasspathResource("database/numeric-9-3-schema.sql"),
                            "/docker-entrypoint-initdb.d/schema.sql");

    static {
        container.start();
    }

    @Autowired private JdbcTemplate jdbcTemplate;
    @Autowired private GoalService goalService;
    @Autowired private ProgressService progressService;

    @ParameterizedTest
    @CsvSource({ "goals, target", "progress, amount" })
    void startup_shouldWidenColumn_whenColumnIsNumeric9_3(String table, String column) {
        Map<String, Object> actual = jdbcTemplate.queryForMap("""
                select numeric_precision, numeric_scale from information_schema.columns
                where table_schema = 'public' and table_name = ? and column_name = ?
                """, table, column);

        assertThat(actual).containsEntry("numeric_precision", 12).containsEntry("numeric_scale", 3);
    }

    @Test
    void startup_shouldKeepExistingRows() {
        assertThat(goalService.getGoalById(OLD_GOAL_ID)).isEqualTo(GoalResponse.builder()
                .id(OLD_GOAL_ID)
                .name("Old Goal")
                .target(new BigDecimal("999999.999"))
                .targetUnit(TargetUnit.NONE)
                .targetPeriod(TargetPeriod.NONE)
                .createdAt(Instant.parse("2024-01-01T10:00:00Z"))
                .updatedAt(Instant.parse("2024-01-02T10:00:00Z"))
                .build());
        assertThat(progressService.getProgress(new ProgressId(OLD_GOAL_ID, LocalDate.of(2024, 1, 3))).amount())
                .isEqualTo(new BigDecimal("812.908"));
    }

    @Test
    void createGoal_shouldSaveTarget_whenTargetAlmostTooBig() {
        Long id = goalService.createGoal(GoalCreateRequest.builder()
                .name("Big Goal")
                .target(MAX_AMOUNT)
                .build()).id();

        assertThat(goalService.getGoalById(id).target()).isEqualTo(MAX_AMOUNT);
    }

    @Test
    void createGoal_shouldSaveUnitAndPeriod_whenColumnsAddedByUpgrade() {
        Long id = goalService.createGoal(GoalCreateRequest.builder()
                .name("Sleep")
                .target(new BigDecimal("56"))
                .targetUnit(TargetUnit.HOURS)
                .targetPeriod(TargetPeriod.WEEK)
                .build()).id();

        GoalResponse actual = goalService.getGoalById(id);

        assertThat(actual.targetUnit()).isEqualTo(TargetUnit.HOURS);
        assertThat(actual.targetPeriod()).isEqualTo(TargetPeriod.WEEK);
    }

    @Test
    void startup_shouldNotLimitUnitsAndPeriodsInDatabase() {
        List<String> checks = jdbcTemplate.queryForList("""
                select pg_get_constraintdef(oid) from pg_constraint
                where conrelid in ('goals'::regclass, 'widgets'::regclass) and contype = 'c'
                """, String.class);

        // the Widget type is a plain enum column, so its constraint shows that the query finds them
        assertThat(checks)
                .anyMatch(check -> check.contains("(type)"))
                .noneMatch(check -> check.contains("target_unit"))
                .noneMatch(check -> check.contains("target_period"));
    }

    @Test
    void updateProgress_shouldSaveAmount_whenAmountAlmostTooBig() {
        ProgressId id = new ProgressId(OLD_GOAL_ID, LocalDate.of(2024, 1, 4));

        progressService.updateProgress(id, new ProgressRequest(MAX_AMOUNT));

        assertThat(progressService.getProgress(id).amount()).isEqualTo(MAX_AMOUNT);
    }
}
