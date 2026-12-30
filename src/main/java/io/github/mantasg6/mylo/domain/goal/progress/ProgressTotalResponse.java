package io.github.mantasg6.mylo.domain.goal.progress;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.Builder;

/**
 * The total Progress of a Goal over one Period of its Target.
 *
 * @param amount Sum of the amounts logged in the Period; 0 when nothing is logged.
 * @param from First day of the Period; null when the Period is {@code LIFETIME}.
 * @param to Last day of the Period; null when the Period is {@code LIFETIME}.
 */
@Builder
public record ProgressTotalResponse(
    BigDecimal amount,
    LocalDate from,
    LocalDate to
) {}
