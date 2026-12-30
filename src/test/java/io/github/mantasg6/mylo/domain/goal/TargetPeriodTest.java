package io.github.mantasg6.mylo.domain.goal;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

public class TargetPeriodTest {

    @ParameterizedTest
    @CsvSource({
        // week across a year end, from its Monday, a middle day and its Sunday
        "WEEK, 2026-12-28, 2026-12-28, 2027-01-03",
        "WEEK, 2027-01-01, 2026-12-28, 2027-01-03",
        "WEEK, 2027-01-03, 2026-12-28, 2027-01-03",
        // the days on either side belong to other weeks
        "WEEK, 2026-12-27, 2026-12-21, 2026-12-27",
        "WEEK, 2027-01-04, 2027-01-04, 2027-01-10",
        "MONTH, 2024-02-10, 2024-02-01, 2024-02-29",
        "MONTH, 2023-02-28, 2023-02-01, 2023-02-28",
        "MONTH, 2026-12-31, 2026-12-01, 2026-12-31",
        "YEAR, 2024-02-29, 2024-01-01, 2024-12-31",
        "YEAR, 2026-01-01, 2026-01-01, 2026-12-31",
        "YEAR, 2026-12-31, 2026-01-01, 2026-12-31",
        "DAY, 2026-12-30, 2026-12-30, 2026-12-30",
        "NONE, 2026-12-30, 2026-12-30, 2026-12-30",
    })
    void firstAndLastDay_shouldEnclosePeriod(TargetPeriod period, LocalDate date, LocalDate first, LocalDate last) {
        assertThat(period.firstDay(date)).isEqualTo(first);
        assertThat(period.lastDay(date)).isEqualTo(last);
    }

    @Test
    void firstAndLastDay_shouldBeNull_whenLifetime() {
        assertThat(TargetPeriod.LIFETIME.firstDay(LocalDate.of(2026, 12, 30))).isNull();
        assertThat(TargetPeriod.LIFETIME.lastDay(LocalDate.of(2026, 12, 30))).isNull();
    }
}
