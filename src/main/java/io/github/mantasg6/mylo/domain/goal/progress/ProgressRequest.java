package io.github.mantasg6.mylo.domain.goal.progress;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

/**
 * The amount of Progress to log.
 *
 * @param amount Amount logged for the Effective Date, replacing any amount logged before: up to 9 integer and 3 decimal digits. An amount of 0 removes the Progress for that day.
 */
@Builder
public record ProgressRequest(
    @NotNull(
        message = "Amount is required"
    )
    @Digits(
        integer = 9,
        fraction = 3,
        message = "Amount must be up to 1 billion with 3 decimal places at most"
    )
    BigDecimal amount
) {}
