package io.github.mantasg6.mylo.core.openapi;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;

/**
 * Turns Javadoc-derived descriptions into clean Markdown.
 * Javadoc keeps the space after each continuation line's {@code *} and renders {@code {@code x}} as HTML;
 * this strips leading whitespace from every line and turns {@code <code>x</code>} into Markdown backticks.
 * Because lines are stripped, indentation-based Markdown (indented code blocks, nested lists) is not supported.
 *
 */
final class JavadocDescriptions {

    private static final Pattern HTML_CODE = Pattern.compile("<code>(.*?)</code>", Pattern.DOTALL);

    private JavadocDescriptions() {}

    static void apply(OpenAPI openApi) {
        if (openApi.getTags() != null) {
            openApi.getTags().forEach(tag -> tag.setDescription(clean(tag.getDescription())));
        }
        if (openApi.getPaths() != null) {
            openApi.getPaths().values().stream()
                    .flatMap(path -> path.readOperations().stream())
                    .forEach(JavadocDescriptions::cleanOperation);
        }
        if (openApi.getComponents() != null) {
            values(openApi.getComponents().getResponses()).forEach(JavadocDescriptions::cleanResponse);
            values(openApi.getComponents().getSchemas()).forEach(JavadocDescriptions::cleanSchema);
        }
    }

    static String clean(String description) {
        if (description == null) {
            return null;
        }
        String stripped = description.lines()
                .map(String::strip)
                .collect(Collectors.joining("\n"));
        return HTML_CODE.matcher(stripped).replaceAll("`$1`");
    }

    private static void cleanOperation(Operation operation) {
        operation.setSummary(clean(operation.getSummary()));
        operation.setDescription(clean(operation.getDescription()));
        if (operation.getParameters() != null) {
            operation.getParameters().forEach(parameter -> parameter.setDescription(clean(parameter.getDescription())));
        }
        if (operation.getRequestBody() != null) {
            operation.getRequestBody().setDescription(clean(operation.getRequestBody().getDescription()));
        }
        values(operation.getResponses()).forEach(JavadocDescriptions::cleanResponse);
    }

    private static void cleanResponse(ApiResponse response) {
        response.setDescription(clean(response.getDescription()));
        values(response.getHeaders()).forEach(header -> header.setDescription(clean(header.getDescription())));
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void cleanSchema(Schema schema) {
        if (schema == null) {
            return;
        }
        schema.setDescription(clean(schema.getDescription()));
        Stream.of(
                        values((Map<String, Schema>) schema.getProperties()).stream(),
                        Stream.of(schema.getItems()),
                        nullSafe(schema.getAllOf()),
                        nullSafe(schema.getOneOf()),
                        nullSafe(schema.getAnyOf()))
                .flatMap(s -> (Stream<Schema>) s)
                .filter(Objects::nonNull)
                .forEach(JavadocDescriptions::cleanSchema);
    }

    private static <T> Collection<T> values(Map<String, T> map) {
        return map == null ? List.of() : map.values();
    }

    @SuppressWarnings("rawtypes")
    private static Stream<Schema> nullSafe(List<Schema> schemas) {
        return schemas == null ? Stream.empty() : schemas.stream();
    }
}
