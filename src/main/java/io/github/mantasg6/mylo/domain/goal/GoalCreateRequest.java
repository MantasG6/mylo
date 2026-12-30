package io.github.mantasg6.mylo.domain.goal;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

/**
 * Details of a Goal to create.
 *
 * @param name Name of the Goal, 1-25 characters.
 * @param target Target amount of the Goal: 0 or more, up to 9 integer and 3 decimal digits.
 * @param targetUnit Unit of the Target, e.g. {@code pages}: up to 10 characters. Omitted or blank means no Unit.
 * @param targetPeriod Period the Target is measured over. Defaults to {@code NONE}: the time span is whatever the user decides.
 */
@Builder
public record GoalCreateRequest(
    @Size(
        min = 1, max = 25,
        message = "Goal name must be 1-25 characters"
    )
    @NotNull(
        message = "Goal must have a name"
    )
    String name,

    @Schema(minimum = "0")
    @NotNull(
        message = "Goal must have a numerical target"
    )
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
