package io.github.mantasg6.mylo.domain.widget;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

/**
 * Details of a Widget to create.
 *
 * @param workspaceId ID of the Workspace the Widget belongs to.
 * @param type Type of the Widget, deciding what its Widget Content is.
 * @param position Position of the Widget in its Workspace: a whole number above 0, not already taken by another Widget in that Workspace.
 * @param contentId ID of the Widget Content: the Goal's ID when {@code type} is {@code GOAL}.
 */
@Builder
public record WidgetCreateRequest(
    @NotNull(message = "Widget must belong to a workspace")
    Long workspaceId,

    @NotNull(message = "Widget must have a type")
    WidgetType type,

    @Schema(minimum = "1")
    @Positive(message = "Widget position must be greater than 0")
    @NotNull(message = "Widget position is required")
    Integer position,

    @NotNull(message = "Widget must have a reference to content")
    Long contentId
) {}
