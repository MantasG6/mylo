package io.github.mantasg6.mylo.domain.goal;

import java.math.BigDecimal;
import java.time.Instant;

import lombok.Builder;

/**
 * A Goal: something the user wants to achieve, measured against a Target.
 *
 * @param id ID of the Goal.
 * @param name Name of the Goal.
 * @param target Target amount of the Goal. Its unit and time span are whatever the user decides.
 * @param createdAt When the Goal was created.
 * @param updatedAt When the Goal was last changed.
 */
@Builder
public record GoalResponse(
    Long id,
    String name,
    BigDecimal target,
    Instant createdAt,
    Instant updatedAt
) {}
