package dev.ai.tourassistant.service.agent.impl;

import dev.ai.tourassistant.dto.ResearchResult;
import dev.ai.tourassistant.dto.TripRequest;
import dev.ai.tourassistant.dto.TripStateNew;
import dev.ai.tourassistant.service.agent.Agent;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.integration.annotation.MessageEndpoint;
import org.springframework.integration.annotation.ServiceActivator;

import static dev.ai.tourassistant.configuration.ChannelsConfiguration.CHS_PLANNING_STATE_TO_STATE_ROUTER;
import static dev.ai.tourassistant.configuration.ChannelsConfiguration.CHS_STATE_ROUTER_TO_RESEARCH_AGENT;
import static dev.ai.tourassistant.configuration.ChatClientsConfiguration.CC_RESSEARCH;

@MessageEndpoint
public class ResearchAgent implements Agent<TripStateNew> {
    private final ChatClient chatClient;

    private final String PROMPT_USER = """
            Research a trip using these requirements:

                            Destination: {destination}
                            Number of days: {days}
                            Total budgetState: {budgetState}
                            Preferences: {preferences}

                            Return suitable attractions, food options
                            and important travel tips.
            """;

    public ResearchAgent(@Qualifier(CC_RESSEARCH) ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @Override
    public String name() {
        return "researchState-agent";
    }

    @Override
    @ServiceActivator(
            inputChannel = CHS_STATE_ROUTER_TO_RESEARCH_AGENT,
            outputChannel = CHS_PLANNING_STATE_TO_STATE_ROUTER
    )
    public TripStateNew enrich(TripStateNew input) {
        TripRequest request = input.request();
        ResearchResult result =chatClient
                .prompt()
                .user(user -> user
                        .text(PROMPT_USER)
                        .param("destination", request.destination())
                        .param("days", request.numberOfDays())
                        .param("budgetState", request.budget())
                        .param("preferences", request.preferences()))
                .call()
                .entity(ResearchResult.class);
        return input.withResearch(result);
    }
}
