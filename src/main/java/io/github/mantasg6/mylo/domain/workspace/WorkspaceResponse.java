package io.github.mantasg6.mylo.domain.workspace;

import java.time.Instant;
import java.util.List;

import io.github.mantasg6.mylo.domain.widget.WidgetResponse;
import lombok.Builder;

/**
 * A Workspace: a named board of Widgets the user arranges.
 *
 * @param id ID of the Workspace.
 * @param name Name of the Workspace.
 * @param widgets Widgets in the Workspace.
 * @param createdAt When the Workspace was created.
 * @param updatedAt When the Workspace was last changed.
 */
@Builder
public record WorkspaceResponse(
    Long id,
    String name,
    List<WidgetResponse<?>> widgets,
    Instant createdAt,
    Instant updatedAt
) { }
