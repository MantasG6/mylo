package io.github.mantasg6.mylo.domain.goal.progress;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.stereotype.Service;

import io.github.mantasg6.mylo.domain.goal.GoalNotFoundException;
import io.github.mantasg6.mylo.domain.goal.GoalRepository;
import lombok.RequiredArgsConstructor;

/**
 * Progress management service.
 *
 */
@Service
@RequiredArgsConstructor
public class ProgressService {

    private final ProgressRepository progressRepository;
    private final ProgressMapper progressMapper;
    private final GoalRepository goalRepository;

    /**
     * Get goal progress for a single provided effective date.
     * If nothing is logged for the provided day of an existing goal, returns result with amount 0.
     *
     * @param id Goal id and effective date.
     * @return Progress Response with amount of progress made in that day.
     * @throws GoalNotFoundException if Goal with provided goalId not found.
     */
    public ProgressResponse getProgress(ProgressId id) {
        Progress progress = progressRepository.findById(id).orElse(null);
        
        if (progress == null) {
            // If goal also doesn't exist, throw
            if (!goalRepository.existsById(id.goalId())) {
                throw new GoalNotFoundException(id.goalId());
            }
            return ProgressResponse.builder().amount(BigDecimal.ZERO).build();
        }

        return progressMapper.toDto(progress);
    }

    /**
     * Update Goal Progress.
     * Creates new progress row if one doesn't exist yet for the given date.
     * An amount of 0, at any scale, means nothing is logged for that day: deletes the progress row
     * if one exists, otherwise saves nothing.
     *
     * @param id Goal id and effective date.
     * @param request Progress Request with the amount to update to.
     * @return Progress Response with the updated amount; only the amount (0) is set when nothing is logged.
     * @throws GoalNotFoundException if Goal with provided goalId not found, whatever the amount.
     */
    public ProgressResponse updateProgress(ProgressId id, ProgressRequest request) {
        Optional<Progress> persistedProgress = progressRepository.findById(id);

        // If neither progress nor goal exists, throw
        if (persistedProgress.isEmpty() && !goalRepository.existsById(id.goalId())) {
            throw new GoalNotFoundException(id.goalId());
        }

        // Any zero (0, 0.0, ...) means nothing logged: delete progress if it exists, save nothing
        if (request.amount().signum() == 0) {
            if (persistedProgress.isPresent()) {
                progressRepository.deleteById(id);
            }
            return ProgressResponse.builder().amount(BigDecimal.ZERO).build();
        }

        // If progress doesn't exist, create new
        Progress progress = persistedProgress.orElseGet(() -> new Progress(id));

        // Finally update the progress
        progress.setAmount(request.amount());
        Progress updated = progressRepository.save(progress);

        return progressMapper.toDto(updated);
    }

    /**
     * Delete all progress associated with a Goal.
     *
     * @param goalId Goal id of the Goal progress to be deleted.
     */
    public void deleteAll(Long goalId) {
        progressRepository.deleteAllByGoalId(goalId);
    }
}
