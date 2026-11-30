package dev.ai.tourassistant.configuration;

import dev.ai.tourassistant.apidocs.AbstractOpenApiDocConfigurer;
import dev.ai.tourassistant.dto.TripPlanningResponse;
import dev.ai.tourassistant.dto.TripRequest;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.http.inbound.RequestMapping;

import static dev.ai.tourassistant.configuration.HttpEndpointsConfiguration.REQUEST_MAPPING_POST_TRIP;

@Slf4j
@Configuration
@ConditionalOnBooleanProperty(value = "springdoc.api-docs.enabled")
public class OpenApiConfiguration extends AbstractOpenApiDocConfigurer {

    private static final String TAG_TRIPS = "Trips";
    private static final String TAG_DESCRIPTION =
            "Endpoints exposed via Spring Integration";

    @Bean
    public OpenApiCustomizer integrationHttpCustomizer(
            @Qualifier(REQUEST_MAPPING_POST_TRIP) RequestMapping postTripRequest) {
        return openApi -> {
            documentGateway(
                    openApi,
                    postTripRequest,
                    TripRequest.class,
                    TripPlanningResponse.class,
                    firstNonBlank(postTripRequest.getConsumes(), "application/json"),
                    firstNonBlank(postTripRequest.getProduces(), "application/json"));

            registerTag(openApi, TAG_TRIPS, TAG_DESCRIPTION);

            log.info(">>> paths: {}", openApi.getPaths().keySet());
            log.info(">>> schemas: {}", openApi.getComponents().getSchemas().keySet());
        };
    }
}