package dev.ai.tourassistant.configuration;

import dev.ai.tourassistant.dto.TripRequest;
import dev.ai.tourassistant.dto.TripPlanningResponse;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.parameters.RequestBody;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static dev.ai.tourassistant.configuration.HttpEndpointsConfiguration.PATH_POST_TRIP_REQUEST;

@Slf4j
@Configuration
public class OpenApiConfiguration {

    @Bean
    public OpenApiCustomizer tripGatewayCustomizer() {
        return openApi -> {
            log.debug(">>> CUSTOMIZER INVOKED");
            registerSchema(openApi, TripRequest.class);
            registerSchema(openApi, TripPlanningResponse.class);

            // 2. Describe the POST /api/trips operation
            Operation postTrips = new Operation()
                    .operationId("createTrip")
                    .summary("Submit a trip request")
                    .description("""
                    Sends a TripRequest into the Spring Integration flow.
                    The reply is the TripPlanningResponse produced by the planning state machine.
                    """)
                    .addTagsItem("Trips")
                    .requestBody(new RequestBody()
                            .required(true)
                            .description("Trip request payload; Content-Type must be application/json")
                            .content(new Content()
                                    .addMediaType("application/json",
                                            new MediaType().schema(ref("TripRequest")))))
                    .responses(new ApiResponses()
                            .addApiResponse("200", new ApiResponse()
                                    .description("Trip planned")
                                    .content(new Content()
                                            .addMediaType("application/json",
                                                    new MediaType().schema(ref("TripPlanningResponse")))))
                            .addApiResponse("415", new ApiResponse()
                                    .description("Unsupported Media Type (only application/json accepted)"))
                            .addApiResponse("500", new ApiResponse()
                                    .description("Planning flow failed")));

            openApi.path(PATH_POST_TRIP_REQUEST, new PathItem().post(postTrips));
            log.debug(">>> paths after customizer: {}", openApi.getPaths().keySet());
            log.debug(">> schemas:  {}", openApi.getComponents() != null
                    ? openApi.getComponents().getSchemas().keySet() : "null");
            if (openApi.getTags() == null || openApi.getTags().stream()
                    .noneMatch(t -> "Trips".equals(t.getName()))) {
                openApi.addTagsItem(new Tag().name("Trips")
                        .description("Trip planning endpoints exposed via Spring Integration"));
            }
        };
    }

    private static void registerSchema(OpenAPI openApi, Class<?> type) {
        var resolved = ModelConverters.getInstance().readAllAsResolvedSchema(type);
        if (resolved == null || resolved.schema == null) return;
        if (openApi.getComponents() == null) {
            openApi.setComponents(new io.swagger.v3.oas.models.Components());
        }
        openApi.getComponents().addSchemas(type.getSimpleName(), resolved.schema);
        // Nested types resolved by ModelConverters end up in resolved.referencedSchemas
        if (resolved.referencedSchemas != null) {
            resolved.referencedSchemas.forEach((name, schema) ->
                    openApi.getComponents().addSchemas(name, schema));
        }
    }

    private static Schema<?> ref(String name) {
        return new Schema<>().$ref("#/components/schemas/" + name);
    }
}
