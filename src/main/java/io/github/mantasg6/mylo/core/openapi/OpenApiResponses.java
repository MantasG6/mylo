package io.github.mantasg6.mylo.core.openapi;

/**
 * Names of the reusable error responses defined in {@link OpenApiConfig}.
 * Reference them from controllers with {@code @ApiResponse(responseCode = "404", ref = OpenApiResponses.NOT_FOUND)}.
 *
 */
public final class OpenApiResponses {

    public static final String BAD_REQUEST = "BadRequest";
    public static final String NOT_FOUND = "NotFound";
    public static final String CONFLICT = "Conflict";

    private OpenApiResponses() {}
}
