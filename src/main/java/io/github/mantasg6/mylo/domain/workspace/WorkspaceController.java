package io.github.mantasg6.mylo.domain.workspace;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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

import io.github.mantasg6.mylo.core.openapi.OpenApiResponses;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;



/**
 * Workspace controller describes API HTTP contract for workspaces.
 *
 */
@Tag(name = "Workspaces", description = "Named boards the user arranges with Widgets.")
@RestController
@RequestMapping(WorkspaceController.WORKSPACES_API)
@RequiredArgsConstructor
public class WorkspaceController {

    private final WorkspaceService workspaceService;

    public static final String WORKSPACES_API = "/api/workspaces";

    /**
     * List all Workspaces, with their Widgets.
     *
     * @return All Workspaces.
     */
    @GetMapping
    public ResponseEntity<List<WorkspaceResponse>> listWorkspaces() {
        return ResponseEntity.ok(workspaceService.getAllWorkspaces());
    }

    /**
     * Get a single Workspace by ID, with its Widgets.
     *
     * @param id ID of the Workspace to retrieve.
     * @return The Workspace.
     */
    @ApiResponse(responseCode = "200")
    @ApiResponse(responseCode = "400", ref = OpenApiResponses.BAD_REQUEST)
    @ApiResponse(responseCode = "404", ref = OpenApiResponses.NOT_FOUND)
    @GetMapping("/{id}")
    public ResponseEntity<WorkspaceResponse> getWorkspace(@PathVariable Long id) {
        return ResponseEntity.ok(workspaceService.getWorkspaceById(id));
    }

    /**
     * Create a Workspace.
     *
     * @param request Details of the Workspace to create.
     * @return The created Workspace.
     */
    @ResponseStatus(HttpStatus.CREATED)
    @ApiResponse(responseCode = "201", headers = @Header(
            name = "Location", description = "URL of the new Workspace",
            schema = @Schema(type = "string", format = "uri")))
    @ApiResponse(responseCode = "400", ref = OpenApiResponses.BAD_REQUEST)
    @PostMapping()
    public ResponseEntity<WorkspaceResponse> createWorkspace(
        @RequestBody @Valid WorkspaceRequest request) {
        WorkspaceResponse created = workspaceService.createWorkspace(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    /**
     * Update an existing Workspace.
     *
     * @param id ID of the Workspace to update.
     * @param request New details of the Workspace.
     * @return The updated Workspace.
     */
    @ApiResponse(responseCode = "200")
    @ApiResponse(responseCode = "400", ref = OpenApiResponses.BAD_REQUEST)
    @ApiResponse(responseCode = "404", ref = OpenApiResponses.NOT_FOUND)
    @PatchMapping("/{id}")
    public ResponseEntity<WorkspaceResponse> updateWorkspace(
            @PathVariable Long id,
            @RequestBody @Valid WorkspaceRequest request) {
        return ResponseEntity.ok(workspaceService.updateWorkspace(id, request));
    }

    /**
     * Delete a Workspace, together with its Widgets. Their Widget Content is not deleted.
     * Deleting a Workspace that does not exist also succeeds.
     *
     * @param id ID of the Workspace to delete.
     * @return Nothing.
     */
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @ApiResponse(responseCode = "400", ref = OpenApiResponses.BAD_REQUEST)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWorkspace(@PathVariable Long id) {
        workspaceService.deleteWorkspace(id);
        return ResponseEntity.noContent().build();
    }
        
}
