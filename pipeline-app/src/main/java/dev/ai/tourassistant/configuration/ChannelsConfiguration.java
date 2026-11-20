package dev.ai.tourassistant.configuration;

import dev.ai.tourassistant.zore.channel.AbstractMessageChannelsConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.config.EnableIntegration;
import org.springframework.messaging.SubscribableChannel;

@Configuration
@EnableIntegration
public class ChannelsConfiguration extends AbstractMessageChannelsConfigurer {
    public static final String CHS_INPUT_TO_PLANNING_SCHED = "chs.input.planning_scheduller";
    public static final String CHS_PLANNING_STATE_TO_STATE_ROUTER = "chs.planning_state.state_router";
    public static final String CHS_STATE_ROUTER_TO_PLANNING_SCHED = "chs.state_router.planning_scheduller";
    public static final String CHS_STATE_ROUTER_TO_RESEARCH_AGENT = "chs.state_router.agent.research";
    public static final String CHS_STATE_ROUTER_TO_BUDGET_AGENT = "chs.state_router.agent.buget";
    public static final String CHS_STATE_ROUTER_TO_ITINERARY_AGENT = "chs.state_router.agent.itinerary";
    public static final String CHS_STATE_ROUTER_TO_REVIEW_AGENT = "chs.state_router.agent.review";
    public static final String CHS_PLANNING_SCHED_OUTPUT = "chs.planning_scheduller.output";

    @Bean(CHS_INPUT_TO_PLANNING_SCHED)
    public SubscribableChannel getInputToPlanSchedulerChannel() {
        return createSubscribableChannel();
    }

    @Bean(CHS_PLANNING_STATE_TO_STATE_ROUTER)
    public SubscribableChannel getPlanningStateToStateRouterChannel() {
        return createSubscribableChannel();
    }
    @Bean(CHS_STATE_ROUTER_TO_PLANNING_SCHED)
    public SubscribableChannel getStateRouterToPlanningStateChannel() {
        return createSubscribableChannel();
    }
    @Bean(CHS_STATE_ROUTER_TO_RESEARCH_AGENT)
    public SubscribableChannel getStateRouterToResearchAgentChannel() {
        return createSubscribableChannel();
    }
    @Bean(CHS_STATE_ROUTER_TO_BUDGET_AGENT)
    public SubscribableChannel getStateRouterToBudgetAgentChannel() {
        return createSubscribableChannel();
    }
    @Bean(CHS_STATE_ROUTER_TO_ITINERARY_AGENT )
    public SubscribableChannel getStateRouterToItineraryAgentChannel() {
        return createSubscribableChannel();
    }
    @Bean(CHS_STATE_ROUTER_TO_REVIEW_AGENT)
    public SubscribableChannel getStateRouterToReviewAgentChannel() {
        return createSubscribableChannel();
    }
    @Bean(CHS_PLANNING_SCHED_OUTPUT)
    public SubscribableChannel PlanningSchedulerOutputChannel() {
        return createSubscribableChannel();
    }
}
