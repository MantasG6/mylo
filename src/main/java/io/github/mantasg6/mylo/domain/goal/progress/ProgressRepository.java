package io.github.mantasg6.mylo.domain.goal.progress;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;


/**
 * Repository for storing Progress in the database.
 *
 */
public interface ProgressRepository extends JpaRepository<Progress, ProgressId> {

    @Modifying
    @Query("delete from Progress p where p.id.goalId = :goalId")
    void deleteAllByGoalId(Long goalId);

    /**
     * Sum all Progress of a Goal.
     *
     * @param goalId Goal id of the Progress to sum.
     * @return The sum, or null if nothing is logged.
     */
    @Query("select sum(p.amount) from Progress p where p.id.goalId = :goalId")
    BigDecimal sumAmount(Long goalId);

    /**
     * Sum the Progress of a Goal between two Effective Dates, both included.
     *
     * @param goalId Goal id of the Progress to sum.
     * @param from First Effective Date to include.
     * @param to Last Effective Date to include.
     * @return The sum, or null if nothing is logged.
     */
    @Query("""
            select sum(p.amount) from Progress p
            where p.id.goalId = :goalId and p.id.effectiveDate between :from and :to
            """)
    BigDecimal sumAmountBetween(Long goalId, LocalDate from, LocalDate to);
}
