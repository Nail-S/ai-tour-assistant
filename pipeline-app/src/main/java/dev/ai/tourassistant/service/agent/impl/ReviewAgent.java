package dev.ai.tourassistant.service.agent.impl;

import dev.ai.tourassistant.dto.ReviewResult;
import dev.ai.tourassistant.dto.TripStateNew;
import dev.ai.tourassistant.service.agent.Agent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.integration.annotation.MessageEndpoint;
import org.springframework.integration.annotation.ServiceActivator;

import static dev.ai.tourassistant.configuration.ChannelsConfiguration.CHS_PLANNING_STATE_TO_STATE_ROUTER;
import static dev.ai.tourassistant.configuration.ChannelsConfiguration.CHS_STATE_ROUTER_TO_REVIEW_AGENT;
import static dev.ai.tourassistant.configuration.ChatClientsConfiguration.CC_REVIEW;

@Slf4j
@MessageEndpoint
public class ReviewAgent implements Agent<TripStateNew> {
    private final ChatClient chatClient;

    private final String PROMPT_USER = """
                            Review the following trip plan.

                            Original request:
                            {request}

                            Research:
                            {researchState}

                            Budget:
                            {budgetState}

                            Itinerary:
                            {itineraryState}

                            Verify:
                            - The itineraryState has the correct number of days.
                            - The total cost is within budgetState.
                            - The activities are practical.
                            - The itineraryState is consistent with the researchState.

                            Return:
                            - Whether the plan is valid
                            - A concise summary
                            - Any issues
                            - Recommendations
                            """;

    public ReviewAgent(@Qualifier(CC_REVIEW) ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @Override
    public String name() {
        return "review-agent";
    }

    @ServiceActivator(
            inputChannel = CHS_STATE_ROUTER_TO_REVIEW_AGENT,
            outputChannel = CHS_PLANNING_STATE_TO_STATE_ROUTER
    )
    @Override
    public TripStateNew enrich(TripStateNew state) {
        log.info("Agent started: {}", name());
        long startTime = System.currentTimeMillis();
        var research = state.research() != null ?  state.research() : "not conducted";
        var budget = state.budget() != null ?  state.budget() : "not estimated";
        var itinerary = state.itinerary() != null ?   state.itinerary() : "not created";
        ReviewResult result = chatClient
                .prompt()
                .user(user -> user
                        .text(PROMPT_USER)
                        .param("request", state.request())
                        .param("researchState", research)
                        .param("budgetState", budget)
                        .param("itineraryState", itinerary)
                ).call()
                .entity(ReviewResult.class);

        long executionTime =
                System.currentTimeMillis() - startTime;

        log.info(
                "Agent completed: {}, executionTimeMs={}, result={}",
                name(),
                executionTime,
                result
        );
        return state.withReview(result);
    }
}
