package io.github.mantasg6.mylo.domain.goal.progress;

import java.time.LocalDate;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github.mantasg6.mylo.core.openapi.OpenApiResponses;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.PastOrPresent;
import lombok.RequiredArgsConstructor;

/**
 * Progress Controller describes API HTTP contract for progress.
 *
 */
@Tag(name = "Progress", description = "Amounts logged towards a Goal, one per Effective Date.")
@RestController
@RequestMapping(ProgressController.PROGRESS_API)
@RequiredArgsConstructor
public class ProgressController {

    private final ProgressService progressService;

    public static final String PROGRESS_API = "/api/goals/{goalId}/progress";

    /**
     * Get the Progress of a Goal on one Effective Date.
     * Returns an amount of 0 when nothing is logged for that day, and currently also when the Goal
     * does not exist (see https://github.com/MantasG6/mylo/issues/3).
     *
     * @param goalId ID of the Goal the Progress is logged for.
     * @param effectiveDate The day to get the Progress for, as {@code YYYY-MM-DD}.
     * @return The Progress for that day.
     */
    @ApiResponse(responseCode = "200")
    @ApiResponse(responseCode = "400", ref = OpenApiResponses.BAD_REQUEST)
    @GetMapping("/{effectiveDate}")
    public ResponseEntity<ProgressResponse> getProgress(
            @PathVariable Long goalId,
            @PathVariable LocalDate effectiveDate
    ) {
        return ResponseEntity.ok(progressService.getProgress(new ProgressId(goalId, effectiveDate)));
    }

    /**
     * Log the Progress of a Goal on one Effective Date.
     * Replaces any amount logged for that day before; an amount of 0 removes it.
     *
     * @param goalId ID of the Goal to log Progress for.
     * @param effectiveDate The day the Progress counts towards, as {@code YYYY-MM-DD}; cannot be in the future.
     * @param request The amount to log.
     * @return The Progress for that day.
     */
    @ApiResponse(responseCode = "200")
    @ApiResponse(responseCode = "400", ref = OpenApiResponses.BAD_REQUEST)
    @ApiResponse(responseCode = "404", ref = OpenApiResponses.NOT_FOUND)
    @PutMapping("/{effectiveDate}")
    public ResponseEntity<ProgressResponse> updateProgress(
            @PathVariable Long goalId,
            @PathVariable @PastOrPresent(message = "Effective Date cannot be in the future")
            LocalDate effectiveDate,
            @RequestBody @Valid ProgressRequest request
    ) {
        return ResponseEntity.ok(progressService.updateProgress(new ProgressId(goalId, effectiveDate), request));
    }
}
