package dev.ai.tourassistant.service.agent.impl;

import dev.ai.tourassistant.dto.BudgetResult;
import dev.ai.tourassistant.dto.ResearchResult;
import dev.ai.tourassistant.dto.TripState;
import dev.ai.tourassistant.service.agent.Agent;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.integration.annotation.MessageEndpoint;
import org.springframework.integration.annotation.ServiceActivator;

import static dev.ai.tourassistant.configuration.ChannelsConfiguration.CHS_PLANNING_STATE_TO_STATE_ROUTER;
import static dev.ai.tourassistant.configuration.ChannelsConfiguration.CHS_STATE_ROUTER_TO_BUDGET_AGENT;
import static dev.ai.tourassistant.configuration.ChatClientsConfiguration.CC_BUDGET;

@MessageEndpoint
public class BudgetAgent implements Agent<TripState> {
    private final String PROMPT_USER = """
                    User request:
                    %s

                    Research produced by the research agent:
                    %s

                    Estimate accommodation, transportation, food and
                    activity costs.

                    The total budgetState must not exceed %s.
                    """;

    private final ChatClient chatClient;

    public BudgetAgent(@Qualifier(CC_BUDGET) ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @Override
    public String name() {
        return "budgetState-agent";
    }

    @Override
    @ServiceActivator(
            inputChannel = CHS_STATE_ROUTER_TO_BUDGET_AGENT,
            outputChannel = CHS_PLANNING_STATE_TO_STATE_ROUTER
    )
    public TripState enrich(TripState state) {
        ResearchResult researchResult = state.research();
        BudgetResult result = chatClient
                .prompt()
                .user(PROMPT_USER.formatted(
                        state.request(),
                        researchResult != null ? researchResult : "",
                        state.request().budget()
                        )
                ).call()
                .entity(BudgetResult.class);
        return state.withBudget(result);
    }
}
