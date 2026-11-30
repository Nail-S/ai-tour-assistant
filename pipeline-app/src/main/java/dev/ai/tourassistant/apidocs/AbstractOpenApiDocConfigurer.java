package dev.ai.tourassistant.apidocs;

import io.swagger.v3.core.converter.AnnotatedType;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.core.converter.ResolvedSchema;
import io.swagger.v3.oas.models.*;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.parameters.RequestBody;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpMethod;
import org.springframework.integration.http.inbound.RequestMapping;

import java.util.*;

@Slf4j
public abstract class AbstractOpenApiDocConfigurer {
    /**
     * Documents one HTTP endpoint described by the given {@link RequestMapping}.
     *
     * @param api          OpenAPI model to mutate
     * @param rm           request mapping (paths, methods, consumes, produces)
     * @param requestType  request payload class, or {@code null} if not applicable
     * @param responseType response payload class, or {@code null} for generic object
     * @param consumes     request content type; falls back to {@code rm.getConsumes()},
     *                     then to {@code application/json}
     * @param produces     response content type; falls back to {@code rm.getProduces()},
     *                     then to {@code application/json}
     */
    protected void documentGateway(OpenAPI api,
                                   RequestMapping rm,
                                   Class<?> requestType,
                                   Class<?> responseType,
                                   String consumes,
                                   String produces) {
        if (rm == null) {
            log.warn(">>> RequestMapping is null — skipping");
            return;
        }
        if (api.getPaths() == null) api.paths(new Paths());
        if (api.getComponents() == null) api.setComponents(new Components());
        if (api.getTags() == null) api.setTags(new ArrayList<>());

        String[] methods = (rm.getMethods() == null || rm.getMethods().length == 0)
                ? new String[]{"GET", "POST"}
                : Arrays.stream(rm.getMethods())
                .map(HttpMethod::name)
                .toArray(String[]::new);

        String effectiveConsumes = firstNonBlank(
                new String[]{consumes}, firstNonBlank(rm.getConsumes(), "application/json"));
        String effectiveProduces = firstNonBlank(
                new String[]{produces}, firstNonBlank(rm.getProduces(), "application/json"));

        for (String path : unionPaths(rm)) {
            for (String method : methods) {
                if (requestType  != null) registerSchema(api, requestType);
                if (responseType != null) registerSchema(api, responseType);

                PathItem item = api.getPaths().getOrDefault(path, new PathItem());
                setOperation(item, method, buildOperation(
                        method, path, requestType, responseType,
                        effectiveConsumes, effectiveProduces));
                api.getPaths().addPathItem(path, item);

                log.info(">>> {} {} (req={}, resp={}, consumes={}, produces={})",
                        method, path, requestType, responseType,
                        effectiveConsumes, effectiveProduces);
            }
        }
    }

    protected void registerTag(OpenAPI api, String name, String description) {
        if (api.getTags() == null) api.setTags(new ArrayList<>());
        if (api.getTags().stream().noneMatch(t -> name.equals(t.getName()))) {
            api.getTags().add(new Tag().name(name).description(description));
        }
    }

    protected Operation buildOperation(String method,
                                       String path,
                                       Class<?> requestType,
                                       Class<?> responseType,
                                       String consumes,
                                       String produces) {
        Operation op = new Operation()
                .operationId(method.toLowerCase() + "_" + path.replaceAll("[^a-zA-Z0-9]", "_"))
                .summary("HTTP " + method + " " + path)
                .responses(new ApiResponses()
                        .addApiResponse("200", new ApiResponse()
                                .description("OK")
                                .content(contentFor(responseType, produces)))
                        .addApiResponse("500", new ApiResponse().description("Flow failed")));

        if (requestType != null) {
            op.setRequestBody(new RequestBody()
                    .required(true)
                    .content(new Content().addMediaType(consumes,
                            new MediaType().schema(ref(requestType)))));
        }
        return op;
    }

    private Content contentFor(Class<?> type, String produces) {
        Schema<?> schema = type != null ? ref(type) : new Schema<>().type("object");
        return new Content().addMediaType(produces, new MediaType().schema(schema));
    }

    private Schema<?> ref(Class<?> type) {
        return new Schema<>().$ref("#/components/schemas/" + type.getSimpleName());
    }

    private List<String> unionPaths(RequestMapping rm) {
        List<String> paths = new ArrayList<>();
        if (rm.getPathPatterns() != null) paths.addAll(Arrays.asList(rm.getPathPatterns()));
        return paths.stream().filter(Objects::nonNull).distinct().toList();
    }

    private void setOperation(PathItem item, String method, Operation op) {
        switch (method.toUpperCase()) {
            case "GET"    -> item.get(op);
            case "POST"   -> item.post(op);
            case "PUT"    -> item.put(op);
            case "DELETE" -> item.delete(op);
            case "PATCH"  -> item.patch(op);
            default -> throw new IllegalArgumentException("Unsupported HTTP method: " + method);
        }
    }

    private void registerSchema(OpenAPI api, Class<?> type) {
        if (api.getComponents().getSchemas() != null
                && api.getComponents().getSchemas().containsKey(type.getSimpleName())) {
            return;
        }
        ResolvedSchema resolved = ModelConverters.getInstance()
                .readAllAsResolvedSchema(new AnnotatedType(type));
        if (resolved == null || resolved.schema == null) {
            return;
        }
        if (api.getComponents().getSchemas() == null) {
            api.getComponents().setSchemas(new LinkedHashMap<>());
        }
        api.getComponents().getSchemas().put(type.getSimpleName(), resolved.schema);
        if (resolved.referencedSchemas != null) {
            resolved.referencedSchemas.forEach((n, s) ->
                    api.getComponents().getSchemas().putIfAbsent(n, s));
        }
    }

    protected final String firstNonBlank(String[] values, String fallback) {
        return (values != null && values.length > 0
                && values[0] != null && !values[0].isBlank())
                ? values[0] : fallback;
    }
}
