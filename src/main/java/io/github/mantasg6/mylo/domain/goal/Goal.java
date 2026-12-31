package io.github.mantasg6.mylo.domain.goal;

import java.math.BigDecimal;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.JdbcType;
import org.hibernate.type.descriptor.jdbc.EnumJdbcType;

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

    // EnumJdbcType, because Hibernate gives a plain enum column a check constraint that ddl-auto: update
    // never extends: saving a Unit or Period added later would fail. It needs the columnDefinition.
    // The database defaults fill the columns for Goals created before they existed.
    @Column(columnDefinition = "varchar(20)", nullable = false)
    @ColumnDefault("'NONE'")
    @Enumerated(EnumType.STRING)
    @JdbcType(EnumJdbcType.class)
    private TargetUnit targetUnit = TargetUnit.NONE;

    @Column(columnDefinition = "varchar(20)", nullable = false)
    @ColumnDefault("'NONE'")
    @Enumerated(EnumType.STRING)
    @JdbcType(EnumJdbcType.class)
    private TargetPeriod targetPeriod = TargetPeriod.NONE;
}
