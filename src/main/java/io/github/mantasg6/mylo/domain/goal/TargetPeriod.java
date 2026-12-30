package io.github.mantasg6.mylo.domain.goal;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

/**
 * Period of a Target: the time span its amount is measured over.
 *
 */
public enum TargetPeriod {
    /** The user set no Period, so Mylo does not interpret the time span of the Target. */
    NONE,
    /** A single day. */
    DAY,
    /** Monday to Sunday. */
    WEEK,
    /** A calendar month. */
    MONTH,
    /** A calendar year. */
    YEAR,
    /** The whole lifetime of the Goal, without a first or last day. */
    LIFETIME;

    /**
     * First day of the Period that contains the given date.
     *
     * @param date Any day in the Period.
     * @return First day, the date itself for {@link #NONE}, or null for {@link #LIFETIME}.
     */
    public LocalDate firstDay(LocalDate date) {
        return switch (this) {
            case NONE, DAY -> date;
            case WEEK -> date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            case MONTH -> date.with(TemporalAdjusters.firstDayOfMonth());
            case YEAR -> date.with(TemporalAdjusters.firstDayOfYear());
            case LIFETIME -> null;
        };
    }

    /**
     * Last day of the Period that contains the given date.
     *
     * @param date Any day in the Period.
     * @return Last day, the date itself for {@link #NONE}, or null for {@link #LIFETIME}.
     */
    public LocalDate lastDay(LocalDate date) {
        return switch (this) {
            case NONE, DAY -> date;
            case WEEK -> date.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
            case MONTH -> date.with(TemporalAdjusters.lastDayOfMonth());
            case YEAR -> date.with(TemporalAdjusters.lastDayOfYear());
            case LIFETIME -> null;
        };
    }
}
