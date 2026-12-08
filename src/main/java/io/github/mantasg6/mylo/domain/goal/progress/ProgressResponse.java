package io.github.mantasg6.mylo.domain.goal.progress;

import java.math.BigDecimal;
import java.time.Instant;

import lombok.Builder;

/**
 * The Progress of a Goal on one Effective Date.
 * When nothing is logged for that day, only {@code amount} (0) is set and the other fields are null.
 *
 * @param id Goal and Effective Date the Progress belongs to; null when nothing is logged.
 * @param amount Amount logged for the Effective Date; 0 when nothing is logged.
 * @param createdAt When Progress was first logged for that day; null when nothing is logged.
 * @param updatedAt When the amount was last changed; null when nothing is logged.
 */
@Builder
public record ProgressResponse(
    ProgressId id,
    BigDecimal amount,
    Instant createdAt,
    Instant updatedAt
) {}
