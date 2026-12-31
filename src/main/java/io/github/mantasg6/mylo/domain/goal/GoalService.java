package io.github.mantasg6.mylo.domain.goal;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.github.mantasg6.mylo.domain.goal.progress.ProgressRepository;
import lombok.RequiredArgsConstructor;

/**
 * Goal management service.
 *
 */
@Service
@RequiredArgsConstructor
public class GoalService {

    private final GoalRepository repository;
    private final GoalMapper mapper;
    private final ProgressRepository progressRepository;

    /**
     * Get all Goals from the database.
     *
     * @return List of all Goals.
     */
    public List<GoalResponse> getAllGoals() {
        return repository.findAll().stream()
                .map(mapper::toDto)
                .toList();
    }

    /**
     * Get Goal by ID.
     *
     * @param id Id of the Goal to retrieve.
     * @return Details of the retrieved Goal.
     * @throws GoalNotFoundException if Goal with provided id not found.
     */
    public GoalResponse getGoalById(Long id) {
        Goal goal = repository.findById(id).orElseThrow(() -> new GoalNotFoundException(id));
        return mapper.toDto(goal);
    }

    /**
     * Creates new Goal.
     *
     * @param request Details of the Goal to be created.
     * @return The created Goal details.
     */
    public GoalResponse createGoal(GoalCreateRequest request) {
        return mapper.toDto(repository.save(mapper.toEntity(request)));
    }

    /**
     * Update Goal of the given ID with the given details.
     *
     * @param id ID of the Goal to be updated.
     * @param request New details of the Goal to be updated.
     * @return New Goal details.
     * @throws GoalNotFoundException if Goal with provided id not found.
     */
    public GoalResponse updateGoal(Long id, GoalUpdateRequest request) {
        Goal goal = repository.findById(id).orElseThrow(() -> new GoalNotFoundException(id));

        Optional.ofNullable(request.name()).ifPresent(goal::setName);
        Optional.ofNullable(request.target()).ifPresent(goal::setTarget);
        Optional.ofNullable(request.targetUnit()).ifPresent(goal::setTargetUnit);
        Optional.ofNullable(request.targetPeriod()).ifPresent(goal::setTargetPeriod);

        return mapper.toDto(repository.save(goal));
    }

    /**
     * Delete Goal with provided ID.
     *
     * @param id ID of the Goal to be deleted.
     */
    @Transactional
    public void deleteGoal(Long id) {
        progressRepository.deleteAllByGoalId(id);
        repository.deleteById(id);
    }
}
