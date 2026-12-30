package io.github.mantasg6.mylo.domain.goal.progress;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import io.github.mantasg6.mylo.domain.goal.Goal;
import io.github.mantasg6.mylo.domain.goal.GoalNotFoundException;
import io.github.mantasg6.mylo.domain.goal.GoalRepository;
import io.github.mantasg6.mylo.domain.goal.TargetPeriod;

@ExtendWith(MockitoExtension.class)
public class ProgressServiceTest {

    @Mock
    private ProgressRepository progressRepository;

    @Mock
    private GoalRepository goalRepository;

    private ProgressService progressService;

    @BeforeEach
    void setUp() {
        ProgressMapper mapper = Mappers.getMapper(ProgressMapper.class);
        progressService = new ProgressService(progressRepository, mapper, goalRepository);
    }

    @Test
    void getProgress_shouldReturnAmount0_whenProgressNotFound() {
        ProgressId id = new ProgressId(1L, LocalDate.of(2000, 3, 2));
        when(progressRepository.findById(id)).thenReturn(Optional.empty());
        when(goalRepository.existsById(1L)).thenReturn(true);

        ProgressResponse actual = progressService.getProgress(id);

        assertThat(actual.id()).isNull();
        assertThat(actual.amount()).isEqualTo(BigDecimal.ZERO);
    }

    @Test
    void getProgress_shouldThrow_whenGoalNotFound() {
        ProgressId id = new ProgressId(1L, LocalDate.of(2000, 3, 2));
        when(progressRepository.findById(id)).thenReturn(Optional.empty());
        when(goalRepository.existsById(1L)).thenReturn(false);

        GoalNotFoundException actual = assertThrows(
                GoalNotFoundException.class,
                () -> progressService.getProgress(id)
        );

        assertThat(actual.getMessage()).isEqualTo("Goal with id 1 not found!");
    }

    @Test
    void getProgress_shouldReturnCorrectAmount_whenProgressExists() {
        ProgressId id = new ProgressId(1L, LocalDate.of(2009, 1, 9));
        Progress progress = new Progress(id);
        progress.setAmount(new BigDecimal("19.23"));
        when(progressRepository.findById(id)).thenReturn(Optional.of(progress));

        ProgressResponse actual = progressService.getProgress(id);

        assertThat(actual.id()).isEqualTo(id);
        assertThat(actual.amount()).isEqualTo(new BigDecimal("19.23"));
    }

    @ParameterizedTest
    @CsvSource({
        "NONE, 2026-12-30, 2026-12-30",
        "DAY, 2026-12-30, 2026-12-30",
        "WEEK, 2026-12-28, 2027-01-03",
        "MONTH, 2026-12-01, 2026-12-31",
        "YEAR, 2026-01-01, 2026-12-31",
    })
    void getTotal_shouldSumDaysOfPeriod(TargetPeriod period, LocalDate from, LocalDate to) {
        when(goalRepository.findById(1L)).thenReturn(Optional.of(goal(period)));
        when(progressRepository.sumAmountBetween(1L, from, to)).thenReturn(new BigDecimal("12.5"));

        ProgressTotalResponse actual = progressService.getTotal(new ProgressId(1L, LocalDate.of(2026, 12, 30)));

        assertThat(actual).isEqualTo(new ProgressTotalResponse(new BigDecimal("12.5"), from, to));
    }

    @Test
    void getTotal_shouldSumAllProgress_whenLifetime() {
        when(goalRepository.findById(1L)).thenReturn(Optional.of(goal(TargetPeriod.LIFETIME)));
        when(progressRepository.sumAmount(1L)).thenReturn(new BigDecimal("99"));

        ProgressTotalResponse actual = progressService.getTotal(new ProgressId(1L, LocalDate.of(2026, 12, 30)));

        assertThat(actual).isEqualTo(new ProgressTotalResponse(new BigDecimal("99"), null, null));
    }

    @ParameterizedTest
    @EnumSource(names = { "WEEK", "LIFETIME" })
    void getTotal_shouldReturnAmount0_whenNothingLogged(TargetPeriod period) {
        // an unstubbed sum is null, like the sum of no rows
        when(goalRepository.findById(1L)).thenReturn(Optional.of(goal(period)));

        ProgressTotalResponse actual = progressService.getTotal(new ProgressId(1L, LocalDate.of(2026, 12, 30)));

        assertThat(actual.amount()).isEqualTo(BigDecimal.ZERO);
    }

    @Test
    void getTotal_shouldThrow_whenGoalNotFound() {
        when(goalRepository.findById(1L)).thenReturn(Optional.empty());

        GoalNotFoundException actual = assertThrows(
                GoalNotFoundException.class,
                () -> progressService.getTotal(new ProgressId(1L, LocalDate.of(2026, 12, 30)))
        );

        assertThat(actual.getMessage()).isEqualTo("Goal with id 1 not found!");
    }

    @Test
    void updateProgress_shouldCreate_whenProgressWithDateNotFound() {
        ProgressId id = new ProgressId(1L, LocalDate.of(2011, 7, 12));
        ProgressRequest request = ProgressRequest.builder().amount(new BigDecimal("10")).build();
        when(progressRepository.findById(id)).thenReturn(Optional.empty());
        Progress newProgressRow = new Progress(id);
        newProgressRow.setAmount(new BigDecimal("10"));
        when(progressRepository.save(any(Progress.class))).thenReturn(newProgressRow);
        when(goalRepository.existsById(1L)).thenReturn(true);

        ProgressResponse actual = progressService.updateProgress(id, request);

        verify(progressRepository).save(any(Progress.class));
        assertThat(actual.id()).isEqualTo(id);
        assertThat(actual.amount()).isEqualTo(new BigDecimal("10"));
    }

    @Test 
    void updateProgress_shouldThrow_whenGoalNotFound() {
        ProgressId id = new ProgressId(1L, LocalDate.of(2011, 9, 9));
        ProgressRequest request = ProgressRequest.builder().amount(new BigDecimal("8")).build();
        when(progressRepository.findById(id)).thenReturn(Optional.empty());
        when(goalRepository.existsById(1L)).thenReturn(false);

        GoalNotFoundException actual = assertThrows(
                GoalNotFoundException.class,
                () -> progressService.updateProgress(id, request)
        );

        assertThat(actual.getMessage()).isEqualTo("Goal with id 1 not found!");
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "0.0", "0.000"})
    void updateProgress_shouldThrow_whenAmount0AndGoalNotFound(String zero) {
        ProgressId id = new ProgressId(1L, LocalDate.of(2011, 9, 10));
        ProgressRequest request = ProgressRequest.builder().amount(new BigDecimal(zero)).build();
        when(progressRepository.findById(id)).thenReturn(Optional.empty());
        when(goalRepository.existsById(1L)).thenReturn(false);

        assertThrows(GoalNotFoundException.class, () -> progressService.updateProgress(id, request));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "0.0", "0.000"})
    void updateProgress_shouldDeleteProgressRow_whenAmount0(String zero) {
        ProgressId id = new ProgressId(1L, LocalDate.of(2009, 4, 23));
        ProgressRequest request = ProgressRequest.builder().amount(new BigDecimal(zero)).build();
        Progress progress = new Progress(id);
        progress.setAmount(new BigDecimal("71"));
        when(progressRepository.findById(id)).thenReturn(Optional.of(progress));

        ProgressResponse actual = progressService.updateProgress(id, request);

        verify(progressRepository).deleteById(id);
        verify(progressRepository, never()).save(any());
        assertThat(actual).isEqualTo(ProgressResponse.builder().amount(BigDecimal.ZERO).build());
    }

    @Test
    void updateProgress_shouldDeleteProgressRow_whenAmount0AndLoggedAmountIs0() {
        ProgressId id = new ProgressId(1L, LocalDate.of(2009, 4, 24));
        ProgressRequest request = ProgressRequest.builder().amount(BigDecimal.ZERO).build();
        Progress progress = new Progress(id);
        progress.setAmount(new BigDecimal("0.000"));
        when(progressRepository.findById(id)).thenReturn(Optional.of(progress));

        progressService.updateProgress(id, request);

        verify(progressRepository).deleteById(id);
        verify(progressRepository, never()).save(any());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "0.0", "0.000"})
    void updateProgress_shouldSaveNothing_whenAmount0AndProgressNotFound(String zero) {
        ProgressId id = new ProgressId(1L, LocalDate.of(2009, 4, 25));
        ProgressRequest request = ProgressRequest.builder().amount(new BigDecimal(zero)).build();
        when(progressRepository.findById(id)).thenReturn(Optional.empty());
        when(goalRepository.existsById(1L)).thenReturn(true);

        ProgressResponse actual = progressService.updateProgress(id, request);

        verify(progressRepository, never()).save(any());
        verify(progressRepository, never()).deleteById(any());
        assertThat(actual).isEqualTo(ProgressResponse.builder().amount(BigDecimal.ZERO).build());
    }

    private static Goal goal(TargetPeriod period) {
        Goal goal = new Goal();
        goal.setTargetPeriod(period);
        return goal;
    }
}
