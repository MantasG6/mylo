package io.github.mantasg6.mylo.domain.widget;

import jakarta.validation.constraints.Positive;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

/**
 * Details of a Widget to update.
 * Omitted fields keep their current value.
 *
 * @param workspaceId ID of the Workspace to move the Widget to. The Widget keeps its Position unless {@code position} is given too.
 * @param type Current type of the Widget. It may only be repeated; a different type is rejected with 400.
 * @param position New Position of the Widget in its Workspace: a whole number above 0, not already taken by another Widget in that Workspace.
 * @param contentId ID of the Widget Content to switch the Widget to: the Goal's ID when the Widget's type is {@code GOAL}.
 */
@Builder
public record WidgetUpdateRequest(
    Long workspaceId,

    WidgetType type,

    @Schema(minimum = "1")
    @Positive(message = "Widget position must be greater than 0")
    Integer position,

    Long contentId
) {}
