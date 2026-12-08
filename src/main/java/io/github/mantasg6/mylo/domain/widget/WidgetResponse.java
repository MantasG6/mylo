package io.github.mantasg6.mylo.domain.widget;

import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

/**
 * A Widget: one tile at a Position in a Workspace, showing its Widget Content.
 *
 * @param id ID of the Widget.
 * @param workspaceId ID of the Workspace the Widget belongs to.
 * @param position Position of the Widget in its Workspace, unique within that Workspace.
 * @param type Type of the Widget, deciding what {@code content} is.
 * @param createdAt When the Widget was created.
 * @param updatedAt When the Widget was last changed.
 * @param content The Widget Content; null for an Empty Widget, whose content was deleted.
 * @param <T> Type of the Widget Content.
 */
@Schema(name = "WidgetResponse")
@Builder
public record WidgetResponse<T>(
    Long id,
    Long workspaceId,
    Integer position,
    WidgetType type,
    Instant createdAt,
    Instant updatedAt,
    T content
) {}
