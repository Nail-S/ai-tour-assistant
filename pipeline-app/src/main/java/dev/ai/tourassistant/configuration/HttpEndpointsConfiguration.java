package dev.ai.tourassistant.configuration;

import dev.ai.tourassistant.dto.TripRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.integration.http.inbound.HttpRequestHandlingMessagingGateway;
import org.springframework.integration.http.inbound.RequestMapping;

import static dev.ai.tourassistant.configuration.ChannelsConfiguration.CHS_INPUT_TO_PLANNING_SCHED;
import static dev.ai.tourassistant.configuration.ChannelsConfiguration.CHS_PLANNING_STATE_TO_STATE_ROUTER;

@Configuration
public class HttpEndpointsConfiguration {
    public static final String PATH_POST_TRIP_REQUEST = "/api/trips";

    @Bean
    public HttpRequestHandlingMessagingGateway inbound() {
        HttpRequestHandlingMessagingGateway gateway =
                new HttpRequestHandlingMessagingGateway(true);
        gateway.setRequestMapping(postTripRequest());
        gateway.setRequestPayloadTypeClass(TripRequest.class);
        gateway.setRequestChannelName(CHS_INPUT_TO_PLANNING_SCHED);
        gateway.setReplyChannelName(CHS_PLANNING_STATE_TO_STATE_ROUTER);
        return gateway;
    }

    @Bean
    public RequestMapping postTripRequest() {
        RequestMapping requestMapping = new RequestMapping();
        requestMapping.setPathPatterns(PATH_POST_TRIP_REQUEST);
        requestMapping.setMethods(HttpMethod.POST);
        requestMapping.setConsumes("application/json");
        return requestMapping;
    }
}
