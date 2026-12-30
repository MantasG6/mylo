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

    private static Goal goal(String name, String target) {
        Goal goal = new Goal();
        goal.setName(name);
        goal.setTarget(new BigDecimal(target));
        return goal;
    }
}
