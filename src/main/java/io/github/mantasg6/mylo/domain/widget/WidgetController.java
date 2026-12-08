package io.github.mantasg6.mylo.domain.widget;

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

import io.github.mantasg6.mylo.domain.widget.WidgetRequest.OnCreate;
import io.github.mantasg6.mylo.domain.widget.WidgetRequest.OnUpdate;
import io.github.mantasg6.mylo.core.openapi.OpenApiResponses;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

/**
 * Widget controller describes API HTTP contract for Widgets.
 *
 */
@Tag(name = "Widgets", description = "Tiles placed at a Position in a Workspace, each showing its Widget Content.")
@RestController
@RequestMapping(WidgetController.WIDGETS_API)
@RequiredArgsConstructor
public class WidgetController {

    public static final String WIDGETS_API = "/api/widgets";

    private final WidgetService widgetService;

    /**
     * List all Widgets, across all Workspaces.
     *
     * @return All Widgets.
     */
    @GetMapping
    public ResponseEntity<List<WidgetResponse<?>>> listWidgets() {
        return ResponseEntity.ok(widgetService.getAllWidgets());
    }

    /**
     * Get a single Widget by ID.
     *
     * @param id ID of the Widget to retrieve.
     * @return The Widget.
     */
    @ApiResponse(responseCode = "200")
    @ApiResponse(responseCode = "400", ref = OpenApiResponses.BAD_REQUEST)
    @ApiResponse(responseCode = "404", ref = OpenApiResponses.NOT_FOUND)
    @GetMapping("/{id}")
    public ResponseEntity<WidgetResponse<?>> getWidget(@PathVariable Long id) {
        return ResponseEntity.ok(widgetService.getWidgetById(id));
    }
    
    /**
     * Create a Widget in a Workspace.
     *
     * @param request Details of the Widget to create.
     * @return The created Widget.
     */
    @ResponseStatus(HttpStatus.CREATED)
    @ApiResponse(responseCode = "201", headers = @Header(
            name = "Location", description = "URL of the new Widget",
            schema = @Schema(type = "string", format = "uri")))
    @ApiResponse(responseCode = "400", ref = OpenApiResponses.BAD_REQUEST)
    @ApiResponse(responseCode = "404", ref = OpenApiResponses.NOT_FOUND)
    @ApiResponse(responseCode = "409", ref = OpenApiResponses.CONFLICT)
    @PostMapping
    public ResponseEntity<WidgetResponse<?>> createWidget(
        @RequestBody @Validated(OnCreate.class) WidgetRequest request
    ) {
        WidgetResponse<?> created = widgetService.createWidget(request);
        
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    /**
     * Update an existing Widget: move it, switch its Widget Content, or fill an Empty Widget.
     * Only the fields present in the request are changed.
     *
     * @param id ID of the Widget to update.
     * @param request Details to update.
     * @return The updated Widget.
     */
    @ApiResponse(responseCode = "200")
    @ApiResponse(responseCode = "400", ref = OpenApiResponses.BAD_REQUEST)
    @ApiResponse(responseCode = "404", ref = OpenApiResponses.NOT_FOUND)
    @ApiResponse(responseCode = "409", ref = OpenApiResponses.CONFLICT)
    @PatchMapping("/{id}")
    public ResponseEntity<WidgetResponse<?>> updateWidget(
        @PathVariable Long id,
        @RequestBody @Validated(OnUpdate.class) WidgetRequest request
    ) {
        return ResponseEntity.ok(widgetService.updateWidget(id, request));
    }

    /**
     * Delete a Widget. Its Widget Content is not deleted.
     * Deleting a Widget that does not exist also succeeds.
     *
     * @param id ID of the Widget to delete.
     * @return Nothing.
     */
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @ApiResponse(responseCode = "400", ref = OpenApiResponses.BAD_REQUEST)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWidget(@PathVariable Long id) {
        widgetService.deleteWidget(id);
        return ResponseEntity.noContent().build();
    }

}
