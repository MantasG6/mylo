package io.github.mantasg6.mylo.domain.goal;

import java.math.BigDecimal;

import org.hibernate.annotations.ColumnDefault;

import io.github.mantasg6.mylo.core.database.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * Goal entity representing goal database table.
 *
 */
@Setter
@Getter
@Entity
@Table(name = "goals")
public class Goal extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(precision = 12, scale = 3, nullable = false)
    private BigDecimal target;

    @Column(length = 10)
    private String targetUnit;

    // the database default fills the column for Goals created before it existed
    @Column(nullable = false)
    @ColumnDefault("'NONE'")
    @Enumerated(EnumType.STRING)
    private TargetPeriod targetPeriod = TargetPeriod.NONE;

    /**
     * Sets the Unit of the Target without surrounding whitespace.
     *
     * @param targetUnit Unit to set; null or blank for none.
     */
    public void setTargetUnit(String targetUnit) {
        this.targetUnit = targetUnit == null || targetUnit.isBlank() ? null : targetUnit.strip();
    }
}
