package io.github.mantasg6.mylo.domain.goal;

/**
 * Unit of a Target: what its amount and the Progress towards it count. Mylo never converts between Units.
 * Stored by name, so never rename or remove a value. The names shown in the UI are in {@code frontend/src/units.ts}.
 *
 */
public enum TargetUnit {
    /** The user set no Unit, so amounts are plain numbers. */
    NONE,
    /** Euro. */
    EUR,
    /** US dollar. */
    USD,
    /** British pound. */
    GBP,
    /** How many times something is done. */
    TIMES,
    /** Pages read or written. */
    PAGES,
    /** Steps walked. */
    STEPS,
    /** Minutes. */
    MINUTES,
    /** Hours. */
    HOURS,
    /** Kilometers. */
    KILOMETERS,
    /** Kilograms. */
    KILOGRAMS,
    /** Liters. */
    LITERS
}
