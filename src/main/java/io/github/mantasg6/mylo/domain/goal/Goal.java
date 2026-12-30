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

    // A String, because Hibernate gives an enum column a check constraint that ddl-auto: update
    // never extends: saving a Unit added later would fail.
    @Column(length = 20, nullable = false)
    @ColumnDefault("'NONE'")
    private String targetUnit = TargetUnit.NONE.name();

    // the database default fills the column for Goals created before it existed
    @Column(nullable = false)
    @ColumnDefault("'NONE'")
    @Enumerated(EnumType.STRING)
    private TargetPeriod targetPeriod = TargetPeriod.NONE;

    public TargetUnit getTargetUnit() {
        return TargetUnit.valueOf(targetUnit);
    }

    public void setTargetUnit(TargetUnit targetUnit) {
        this.targetUnit = targetUnit.name();
    }
}
