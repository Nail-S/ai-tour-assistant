package dev.ai.tourassistant.service.agent.impl;

import dev.ai.tourassistant.dto.ItineraryResult;
import dev.ai.tourassistant.dto.TripStateNew;
import dev.ai.tourassistant.service.agent.Agent;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.integration.annotation.MessageEndpoint;
import org.springframework.integration.annotation.ServiceActivator;

import static dev.ai.tourassistant.configuration.ChannelsConfiguration.CHS_PLANNING_STATE_TO_STATE_ROUTER;
import static dev.ai.tourassistant.configuration.ChannelsConfiguration.CHS_STATE_ROUTER_TO_ITINERARY_AGENT;
import static dev.ai.tourassistant.configuration.ChatClientsConfiguration.CC_ITINERARY;

@MessageEndpoint
public class ItineraryAgent implements Agent<TripStateNew> {

    private final ChatClient chatClient;

    private final String USER_PROMPT = """
                        Create a {days}-day itineraryState.

                        Request:
                        {request}

                        Research:
                        {researchState}

                        Budget:
                        {budgetState}

                        The total estimated cost must remain
                        within the approved budgetState.
                        """;

    public ItineraryAgent(@Qualifier(CC_ITINERARY) ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @Override
    public String name() {
        return "itineraryState-agent";
    }

    @Override
    @ServiceActivator(
            inputChannel = CHS_STATE_ROUTER_TO_ITINERARY_AGENT,
            outputChannel = CHS_PLANNING_STATE_TO_STATE_ROUTER
    )
    public TripStateNew enrich(TripStateNew input) {
        int days = Math.max(input.request().numberOfDays(), 1);
        var research = input.research() != null ? input.research() : "not conducted";
        var budget = input.budget() != null ? input.budget() : "not estimated";

        ItineraryResult result = chatClient
                        .prompt()
                        .user(user -> user
                                .text(USER_PROMPT)
                                .param("days",  days)
                                .param("request", input.request())
                                .param("researchState", research)
                                .param("budgetState", budget))
                        .call()
                        .entity(ItineraryResult.class);
        return input.withItinerary(result);
    }
}
