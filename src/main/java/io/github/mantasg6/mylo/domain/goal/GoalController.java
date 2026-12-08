package io.github.mantasg6.mylo.domain.goal;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import io.github.mantasg6.mylo.domain.goal.GoalRequest.OnCreate;
import io.github.mantasg6.mylo.domain.goal.GoalRequest.OnUpdate;
import io.github.mantasg6.mylo.core.openapi.OpenApiResponses;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

/**
 * Goal controller describes API HTTP contract for Goals.
 *
 */
@Tag(name = "Goals", description = "Goals the user wants to achieve, each measured against a Target.")
@RestController
@RequestMapping(GoalController.GOALS_API)
@RequiredArgsConstructor
public class GoalController {

    private final GoalService goalService;

    public static final String GOALS_API = "/api/goals";

    /**
     * List all Goals.
     *
     * @return All Goals.
     */
    @GetMapping
    public ResponseEntity<List<GoalResponse>> listGoals() {
        return ResponseEntity.ok(goalService.getAllGoals());
    }

    /**
     * Get a single Goal by ID.
     *
     * @param id ID of the Goal to retrieve.
     * @return The Goal.
     */
    @ApiResponse(responseCode = "200")
    @ApiResponse(responseCode = "400", ref = OpenApiResponses.BAD_REQUEST)
    @ApiResponse(responseCode = "404", ref = OpenApiResponses.NOT_FOUND)
    @GetMapping("/{id}")
    public ResponseEntity<GoalResponse> getGoal(@PathVariable Long id) {
        return ResponseEntity.ok(goalService.getGoalById(id));
    }

    /**
     * Create a new Goal.
     *
     * @param request Details of the Goal to be created.
     * @return The created Goal.
     */
    @ResponseStatus(HttpStatus.CREATED)
    @ApiResponse(responseCode = "201", headers = @Header(
            name = "Location", description = "URL of the new Goal",
            schema = @Schema(type = "string", format = "uri")))
    @ApiResponse(responseCode = "400", ref = OpenApiResponses.BAD_REQUEST)
    @PostMapping
    public ResponseEntity<GoalResponse> createGoal(
            @RequestBody
            @Validated(OnCreate.class)
            GoalRequest request
    ) {
        GoalResponse created = goalService.createGoal(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    /**
     * Update an existing Goal.
     * Only the fields present in the request are changed.
     *
     * @param id ID of the Goal to update.
     * @param request Details to update.
     * @return The updated Goal.
     */
    @ApiResponse(responseCode = "200")
    @ApiResponse(responseCode = "400", ref = OpenApiResponses.BAD_REQUEST)
    @ApiResponse(responseCode = "404", ref = OpenApiResponses.NOT_FOUND)
    @PatchMapping("/{id}")
    public ResponseEntity<GoalResponse> updateGoal(
        @PathVariable Long id,
        @RequestBody @Validated(OnUpdate.class) GoalRequest request
    ) {
        return ResponseEntity.ok(goalService.updateGoal(id, request));
    }

    /**
     * Delete a Goal, together with all its Progress.
     * Widgets showing the Goal stay in their Workspaces as Empty Widgets.
     * Deleting a Goal that does not exist also succeeds.
     *
     * @param id ID of the Goal to delete.
     * @return Nothing.
     */
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @ApiResponse(responseCode = "400", ref = OpenApiResponses.BAD_REQUEST)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGoal(@PathVariable Long id) {
        goalService.deleteGoal(id);
        return ResponseEntity.noContent().build();
    }
}
