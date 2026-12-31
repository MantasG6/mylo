package io.github.mantasg6.mylo.domain.goal;

/**
 * Period of a Target: the time span its amount is meant for.
 *
 */
public enum TargetPeriod {
    /** The user set no Period, so the time span is whatever the user decides. */
    NONE,
    /** A day. */
    DAY,
    /** A week. */
    WEEK,
    /** A month. */
    MONTH,
    /** A year. */
    YEAR,
    /** The whole lifetime of the Goal. */
    LIFETIME
}
