package io.github.mantasg6.mylo.domain.goal;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

/**
 * Details of a Goal to create or update.
 * On update, omitted fields keep their current value.
 *
 * @param name Name of the Goal, 1-25 characters. Required on create.
 * @param target Target amount of the Goal: 0 or more, up to 9 integer and 3 decimal digits. Its unit and time span are whatever the user decides. Required on create.
 */
@Builder
public record GoalRequest(
    @Size(
        min = 1, max = 25,
        message = "Goal name must be 1-25 characters",
        groups = { OnCreate.class, OnUpdate.class }
    )
    @NotNull(
        message = "Goal must have a name",
        groups = OnCreate.class
    )
    String name,

    @Schema(minimum = "0")
    @NotNull(
        message = "Goal must have a numerical target",
        groups = OnCreate.class
    )
    @Digits(
        integer = 9,
        fraction = 3,
        message = "Target must be up to 1 billion with 3 decimal places at most",
        groups = { OnCreate.class, OnUpdate.class }
    )
    @PositiveOrZero(
        message = "Target cannot be negative",
        groups = { OnCreate.class, OnUpdate.class }
    )
    BigDecimal target
) {
    public interface OnCreate {}
    public interface OnUpdate {}
}
