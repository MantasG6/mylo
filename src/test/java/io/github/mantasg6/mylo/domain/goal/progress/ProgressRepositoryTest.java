package io.github.mantasg6.mylo.domain.goal.progress;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

import io.github.mantasg6.mylo.core.database.JpaConfig;
import io.github.mantasg6.mylo.domain.goal.Goal;
import io.github.mantasg6.mylo.domain.goal.GoalRepository;

@DataJpaTest
@Import(JpaConfig.class)
@TestInstance(Lifecycle.PER_CLASS)
public class ProgressRepositoryTest {

    @Autowired
    private ProgressRepository progressRepository;

    @Autowired
    private TestEntityManager testEntityManager;

    @Autowired
    private GoalRepository goalRepository;

    private Goal goal;

    @BeforeAll
    void setUpGoal() {
        goal = new Goal();
        goal.setName("Test Goal");
        goal.setTarget(new BigDecimal("1000"));
        goalRepository.save(goal);
    }

    @AfterAll
    void cleanUpGoal() {
        goalRepository.deleteAll();
    }

    @BeforeEach
    void cleanUpProgress() {
        progressRepository.deleteAll();
    }

    @Test
    void save_shouldNotRoundAmount_whenAmount3Decimals() {
        Progress progress = new Progress();
        ProgressId id = new ProgressId(goal.getId(), LocalDate.of(2000, 01, 19));
        progress.setId(id);
        progress.setAmount(new BigDecimal("99.107"));

        progressRepository.save(progress);
        testEntityManager.flush();
        testEntityManager.clear();
        Progress saved = progressRepository.findById(id).orElseThrow();

        assertThat(saved.getAmount()).isEqualTo(new BigDecimal("99.107"));
    }

    @Test
    void save_shouldKeepAmount_whenAmountAlmostTooBig() {
        ProgressId id = new ProgressId(goal.getId(), LocalDate.of(2000, 01, 20));
        Progress progress = new Progress(id);
        progress.setAmount(new BigDecimal("999999999.999"));

        progressRepository.save(progress);
        testEntityManager.flush();
        testEntityManager.clear();
        Progress saved = progressRepository.findById(id).orElseThrow();

        assertThat(saved.getAmount()).isEqualTo(new BigDecimal("999999999.999"));
    }

    @Test
    void sumAmountBetween_shouldIncludeBothEndsOnly_whenOtherDaysLogged() {
        log(LocalDate.of(2026, 12, 27), "100");
        log(LocalDate.of(2026, 12, 28), "3");
        log(LocalDate.of(2027, 1, 3), "4.5");
        log(LocalDate.of(2027, 1, 4), "100");

        assertThat(progressRepository.sumAmountBetween(
                goal.getId(), LocalDate.of(2026, 12, 28), LocalDate.of(2027, 1, 3))).isEqualByComparingTo("7.5");
    }

    @Test
    void sumAmount_shouldAddAllDaysOfOneGoal() {
        Goal otherGoal = new Goal();
        otherGoal.setName("Other Goal");
        otherGoal.setTarget(BigDecimal.TEN);
        testEntityManager.persist(otherGoal);
        log(LocalDate.of(2020, 1, 1), "999999999.999");
        log(LocalDate.of(2026, 12, 28), "999999999.999");
        Progress other = new Progress(new ProgressId(otherGoal.getId(), LocalDate.of(2026, 12, 28)));
        other.setAmount(BigDecimal.ONE);
        progressRepository.save(other);

        assertThat(progressRepository.sumAmount(goal.getId())).isEqualByComparingTo("1999999999.998");
    }

    @Test
    void sums_shouldBeNull_whenNothingLogged() {
        assertThat(progressRepository.sumAmount(goal.getId())).isNull();
        assertThat(progressRepository.sumAmountBetween(
                goal.getId(), LocalDate.of(2026, 12, 28), LocalDate.of(2027, 1, 3))).isNull();
    }

    private void log(LocalDate effectiveDate, String amount) {
        Progress progress = new Progress(new ProgressId(goal.getId(), effectiveDate));
        progress.setAmount(new BigDecimal(amount));
        progressRepository.save(progress);
    }
}
