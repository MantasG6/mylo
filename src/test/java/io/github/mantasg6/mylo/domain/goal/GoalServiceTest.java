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

        assertThat(actual.targetUnit()).isEqualTo(TargetUnit.PAGES);
        assertThat(actual.targetPeriod()).isEqualTo(TargetPeriod.WEEK);
    }

    @Test
    void updateGoal_shouldChangeOnlyUnit_whenOnlyUnitGiven() {
        when(goalRepository.findById(1L)).thenReturn(Optional.of(weeklyPagesGoal()));

        GoalResponse actual = goalService.updateGoal(1L,
                GoalUpdateRequest.builder().targetUnit(TargetUnit.HOURS).build());

        assertThat(actual.targetUnit()).isEqualTo(TargetUnit.HOURS);
        assertThat(actual.targetPeriod()).isEqualTo(TargetPeriod.WEEK);
    }

    @Test
    void updateGoal_shouldChangeOnlyPeriod_whenOnlyPeriodGiven() {
        when(goalRepository.findById(1L)).thenReturn(Optional.of(weeklyPagesGoal()));

        GoalResponse actual = goalService.updateGoal(1L,
                GoalUpdateRequest.builder().targetPeriod(TargetPeriod.MONTH).build());

        assertThat(actual.targetUnit()).isEqualTo(TargetUnit.PAGES);
        assertThat(actual.targetPeriod()).isEqualTo(TargetPeriod.MONTH);
    }

    @Test
    void updateGoal_shouldClearOnlyUnit_whenUnitNone() {
        when(goalRepository.findById(1L)).thenReturn(Optional.of(weeklyPagesGoal()));

        GoalResponse actual = goalService.updateGoal(1L,
                GoalUpdateRequest.builder().targetUnit(TargetUnit.NONE).build());

        assertThat(actual.targetUnit()).isEqualTo(TargetUnit.NONE);
        assertThat(actual.targetPeriod()).isEqualTo(TargetPeriod.WEEK);
    }

    @Test
    void updateGoal_shouldClearOnlyPeriod_whenPeriodNone() {
        when(goalRepository.findById(1L)).thenReturn(Optional.of(weeklyPagesGoal()));

        GoalResponse actual = goalService.updateGoal(1L,
                GoalUpdateRequest.builder().targetPeriod(TargetPeriod.NONE).build());

        assertThat(actual.targetUnit()).isEqualTo(TargetUnit.PAGES);
        assertThat(actual.targetPeriod()).isEqualTo(TargetPeriod.NONE);
    }

    @Test
    void createGoal_shouldHaveUnitAndPeriodNone_whenOmitted() {
        GoalResponse actual = goalService.createGoal(GoalCreateRequest.builder()
                .name("Run").target(BigDecimal.TEN).build());

        assertThat(actual.targetUnit()).isEqualTo(TargetUnit.NONE);
        assertThat(actual.targetPeriod()).isEqualTo(TargetPeriod.NONE);
    }

    @Test
    void createGoal_shouldKeepUnitAndPeriod_whenGiven() {
        GoalResponse actual = goalService.createGoal(GoalCreateRequest.builder()
                .name("Save").target(BigDecimal.TEN)
                .targetUnit(TargetUnit.EUR).targetPeriod(TargetPeriod.YEAR).build());

        assertThat(actual.targetUnit()).isEqualTo(TargetUnit.EUR);
        assertThat(actual.targetPeriod()).isEqualTo(TargetPeriod.YEAR);
    }

    private static Goal weeklyPagesGoal() {
        Goal goal = goal("Read", "20");
        goal.setTargetUnit(TargetUnit.PAGES);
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
