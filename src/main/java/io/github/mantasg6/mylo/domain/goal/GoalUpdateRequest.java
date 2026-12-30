package io.github.mantasg6.mylo.domain.goal;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

/**
 * Details of a Goal to update.
 * Omitted fields keep their current value.
 *
 * @param name New name of the Goal, 1-25 characters.
 * @param target New Target amount of the Goal: 0 or more, up to 9 integer and 3 decimal digits.
 * @param targetUnit New Unit of the Target, e.g. {@code pages}: up to 10 characters. An empty Unit clears it.
 * @param targetPeriod New Period the Target is measured over. {@code NONE} clears it.
 */
@Builder
public record GoalUpdateRequest(
    @Size(
        min = 1, max = 25,
        message = "Goal name must be 1-25 characters"
    )
    String name,

    @Schema(minimum = "0")
    @Digits(
        integer = 9,
        fraction = 3,
        message = "Target must be up to 1 billion with 3 decimal places at most"
    )
    @PositiveOrZero(
        message = "Target cannot be negative"
    )
    BigDecimal target,

    @Size(
        max = 10,
        message = "Unit must be 10 characters or fewer"
    )
    String targetUnit,

    TargetPeriod targetPeriod
) {}
