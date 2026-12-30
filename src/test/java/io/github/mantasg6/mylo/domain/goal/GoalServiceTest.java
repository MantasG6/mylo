package io.github.mantasg6.mylo.domain.goal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import io.github.mantasg6.mylo.domain.goal.progress.ProgressRepository;

@ExtendWith(MockitoExtension.class)
public class GoalServiceTest {

    @Mock
    private GoalRepository goalRepository;

    @Mock
    private ProgressRepository progressRepository;

    private GoalService goalService;

    @BeforeEach
    void setUp() {
        goalService = new GoalService(goalRepository, Mappers.getMapper(GoalMapper.class), progressRepository);
        when(goalRepository.save(any(Goal.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void updateGoal_shouldUpdateTarget_whenTargetGiven() {
        when(goalRepository.findById(1L)).thenReturn(Optional.of(goal("Run", "10")));

        GoalResponse actual = goalService.updateGoal(1L, GoalUpdateRequest.builder().target(new BigDecimal("7")).build());

        assertThat(actual.name()).isEqualTo("Run");
        assertThat(actual.target()).isEqualByComparingTo("7");
    }

    @Test
    void updateGoal_shouldKeepTarget_whenOnlyNameGiven() {
        when(goalRepository.findById(1L)).thenReturn(Optional.of(goal("Run", "10")));

        GoalResponse actual = goalService.updateGoal(1L, GoalUpdateRequest.builder().name("Walk").build());

        assertThat(actual.name()).isEqualTo("Walk");
        assertThat(actual.target()).isEqualByComparingTo("10");
    }

    @Test
    void updateGoal_shouldKeepUnitAndPeriod_whenOmitted() {
        when(goalRepository.findById(1L)).thenReturn(Optional.of(weeklyPagesGoal()));

        GoalResponse actual = goalService.updateGoal(1L, GoalUpdateRequest.builder().name("Walk").build());

        assertThat(actual.targetUnit()).isEqualTo("pages");
        assertThat(actual.targetPeriod()).isEqualTo(TargetPeriod.WEEK);
    }

    @Test
    void updateGoal_shouldChangeUnitAndPeriod_whenGiven() {
        when(goalRepository.findById(1L)).thenReturn(Optional.of(weeklyPagesGoal()));

        GoalResponse actual = goalService.updateGoal(1L, GoalUpdateRequest.builder()
                .targetUnit(" h ").targetPeriod(TargetPeriod.MONTH).build());

        assertThat(actual.targetUnit()).isEqualTo("h");
        assertThat(actual.targetPeriod()).isEqualTo(TargetPeriod.MONTH);
    }

    @Test
    void updateGoal_shouldClearOnlyUnit_whenUnitEmpty() {
        when(goalRepository.findById(1L)).thenReturn(Optional.of(weeklyPagesGoal()));

        GoalResponse actual = goalService.updateGoal(1L, GoalUpdateRequest.builder().targetUnit("").build());

        assertThat(actual.targetUnit()).isNull();
        assertThat(actual.targetPeriod()).isEqualTo(TargetPeriod.WEEK);
    }

    @Test
    void updateGoal_shouldClearOnlyPeriod_whenPeriodNone() {
        when(goalRepository.findById(1L)).thenReturn(Optional.of(weeklyPagesGoal()));

        GoalResponse actual = goalService.updateGoal(1L,
                GoalUpdateRequest.builder().targetPeriod(TargetPeriod.NONE).build());

        assertThat(actual.targetUnit()).isEqualTo("pages");
        assertThat(actual.targetPeriod()).isEqualTo(TargetPeriod.NONE);
    }

    @Test
    void createGoal_shouldHaveNoUnitAndPeriodNone_whenOmitted() {
        GoalResponse actual = goalService.createGoal(GoalCreateRequest.builder()
                .name("Run").target(BigDecimal.TEN).build());

        assertThat(actual.targetUnit()).isNull();
        assertThat(actual.targetPeriod()).isEqualTo(TargetPeriod.NONE);
    }

    @Test
    void createGoal_shouldStripUnitAndKeepPeriod_whenGiven() {
        GoalResponse actual = goalService.createGoal(GoalCreateRequest.builder()
                .name("Read").target(BigDecimal.TEN).targetUnit(" pages ").targetPeriod(TargetPeriod.YEAR).build());

        assertThat(actual.targetUnit()).isEqualTo("pages");
        assertThat(actual.targetPeriod()).isEqualTo(TargetPeriod.YEAR);
    }

    @Test
    void createGoal_shouldHaveNoUnit_whenUnitBlank() {
        GoalResponse actual = goalService.createGoal(GoalCreateRequest.builder()
                .name("Read").target(BigDecimal.TEN).targetUnit("   ").build());

        assertThat(actual.targetUnit()).isNull();
    }

    private static Goal weeklyPagesGoal() {
        Goal goal = goal("Read", "20");
        goal.setTargetUnit("pages");
        goal.setTargetPeriod(TargetPeriod.WEEK);
        return goal;
    }

    private static Goal goal(String name, String target) {
        Goal goal = new Goal();
        goal.setName(name);
        goal.setTarget(new BigDecimal(target));
        return goal;
    }
}
