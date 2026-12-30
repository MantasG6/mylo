package io.github.mantasg6.mylo.domain.widget;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

/**
 * Details of a Widget to create or update.
 * On update, omitted fields keep their current value.
 *
 * @param workspaceId ID of the Workspace the Widget belongs to. Required on create; on update, moves the Widget to another Workspace, keeping its Position unless {@code position} is given too.
 * @param type Type of the Widget, deciding what its Widget Content is. Required on create; on update it may only repeat the current type, a different type is rejected with 400.
 * @param position Position of the Widget in its Workspace: a whole number above 0, not already taken by another Widget in that Workspace. Required on create.
 * @param contentId ID of the Widget Content: the Goal's ID when {@code type} is {@code GOAL}. Required on create; on update, switches the Widget to other content.
 */
@Builder
public record WidgetRequest(
    @NotNull(message = "Widget must belong to a workspace", groups = OnCreate.class)
    Long workspaceId,

    @NotNull(message = "Widget must have a type", groups = OnCreate.class)
    @Enumerated(EnumType.STRING)
    WidgetType type,

    @Schema(minimum = "1")
    @Positive(message = "Widget position must be greater than 0", groups = { OnCreate.class, OnUpdate.class })
    @NotNull(message = "Widget position is required", groups = OnCreate.class)
    Integer position,

    @NotNull(message = "Widget must have a reference to content", groups = OnCreate.class)
    Long contentId
) {
    public interface OnCreate {}
    public interface OnUpdate {}
}
