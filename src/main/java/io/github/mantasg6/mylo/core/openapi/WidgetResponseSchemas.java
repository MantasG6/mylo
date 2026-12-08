package io.github.mantasg6.mylo.core.openapi;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import io.github.mantasg6.mylo.domain.goal.GoalResponse;
import io.github.mantasg6.mylo.domain.widget.WidgetResponse;
import io.github.mantasg6.mylo.domain.widget.WidgetType;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.media.Discriminator;
import io.swagger.v3.oas.models.media.Schema;

/**
 * Describes the polymorphic Widget Content of {@link WidgetResponse}.
 * springdoc renders the generic {@code content} as an untyped object; this replaces the generated
 * {@code WidgetResponse} schema with a {@code oneOf} per {@link WidgetType}, discriminated by {@code type}.
 *
 */
final class WidgetResponseSchemas {

    private static final String WIDGET_RESPONSE = "WidgetResponse";
    private static final String REF_PREFIX = "#/components/schemas/";
    /** Name springdoc gives {@code WidgetResponse<?>} when nested in another schema, e.g. a Workspace's widgets. */
    private static final String NESTED_GENERATED = "WidgetResponseObject";

    private WidgetResponseSchemas() {}

    /**
     * Widget Content shown by each Widget type.
     * The switch is exhaustive, so adding a {@link WidgetType} fails compilation until it is documented here.
     */
    private static Class<?> contentOf(WidgetType type) {
        return switch (type) {
            case GOAL -> GoalResponse.class;
        };
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    static void apply(OpenAPI openApi) {
        Map<String, Schema> schemas = openApi.getComponents().getSchemas();
        Schema<?> generated = schemas.get(WIDGET_RESPONSE);
        if (generated == null) {
            return;
        }

        Schema<?> polymorphic = new Schema<>()
                .description(generated.getDescription())
                .discriminator(new Discriminator().propertyName("type"));

        for (WidgetType type : WidgetType.values()) {
            Class<?> content = contentOf(type);
            if (!schemas.containsKey(content.getSimpleName())) {
                // springdoc only generates (and documents) schemas it reaches from an endpoint
                throw new IllegalStateException("No generated schema for Widget Content " + content.getSimpleName()
                        + " of Widget type " + type + "; expose it from an endpoint so springdoc documents it.");
            }

            String name = typeSchemaName(type);
            schemas.put(name, typed(generated, type, content.getSimpleName()));
            polymorphic.addOneOfItem(new Schema<>().$ref(name));
            polymorphic.getDiscriminator().mapping(type.name(), REF_PREFIX + name);
        }

        schemas.put(WIDGET_RESPONSE, polymorphic);
        repointNested(schemas);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void repointNested(Map<String, Schema> schemas) {
        if (schemas.remove(NESTED_GENERATED) == null) {
            return;
        }
        String from = REF_PREFIX + NESTED_GENERATED;
        String to = REF_PREFIX + WIDGET_RESPONSE;
        schemas.values().stream()
                .filter(schema -> schema.getProperties() != null)
                .flatMap(schema -> ((Map<String, Schema>) schema.getProperties()).values().stream())
                .flatMap(property -> Stream.of(property, property.getItems()))
                .filter(schema -> schema != null && from.equals(schema.get$ref()))
                .forEach(schema -> schema.set$ref(to));
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static Schema<?> typed(Schema<?> generated, WidgetType type, String contentSchema) {
        Map<String, Schema> properties = new LinkedHashMap<>(generated.getProperties());
        Set<String> required = new LinkedHashSet<>();
        if (generated.getRequired() != null) {
            required.addAll(generated.getRequired());
        }
        // the discriminator must be present in every schema it maps to
        required.add("type");
        Schema<?> generatedType = properties.get("type");
        Schema<?> generatedContent = properties.get("content");

        properties.put("type", new Schema<>()
                .types(Set.of("string"))
                .description(generatedType == null ? null : generatedType.getDescription())
                ._enum(List.of(type.name())));
        properties.put("content", new Schema<>()
                .description(generatedContent == null ? null : generatedContent.getDescription())
                .anyOf(List.of(
                        new Schema<>().$ref(contentSchema),
                        new Schema<>().types(Set.of("null")))));

        Schema<?> typed = new Schema<>()
                .types(Set.of("object"))
                .description("A Widget of type `" + type.name() + "`, showing a " + contentSchema + ".");
        typed.setProperties(properties);
        typed.setRequired(List.copyOf(required));
        return typed;
    }

    private static String typeSchemaName(WidgetType type) {
        String name = type.name();
        return name.charAt(0) + name.substring(1).toLowerCase() + WIDGET_RESPONSE;
    }
}
