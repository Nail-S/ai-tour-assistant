package dev.ai.tourassistant.service.router;

import dev.ai.tourassistant.dto.TripState;
import lombok.extern.slf4j.Slf4j;
import org.springframework.integration.annotation.MessageEndpoint;
import org.springframework.integration.annotation.Router;

import static dev.ai.tourassistant.configuration.ChannelsConfiguration.*;

@Slf4j
@MessageEndpoint
public class PlanningStateRouter {
    private final int MAX_ATTEMPTS = 4;

    @Router(
            inputChannel = CHS_PLANNING_STATE_TO_STATE_ROUTER
    )
    public String route(TripState tripState) {
        if(tripState.attempts() > MAX_ATTEMPTS) {
            log.error("Trip attempts exceeded for trip state with id: {}", tripState.id());
            return CHS_STATE_ROUTER_TO_PLANNING_SCHED;
        }
        if (!tripState.isRessearched()) {
            log.info("Sending a trip planning reques for research {}", tripState.request());
            return CHS_STATE_ROUTER_TO_RESEARCH_AGENT;
        }
        if (!tripState.isBudgetProcessed()) {
            log.info("Sending a trip planning request for budget evaluation {}", tripState.request());
            return CHS_STATE_ROUTER_TO_BUDGET_AGENT;
        } else if(!tripState.withinBudget()) {
            log.info(
                    "Trip planning task is dermibnated due to running out of planned budget: {}",
                    tripState.request().budget()
            );
            return CHS_STATE_ROUTER_TO_PLANNING_SCHED;
        }
        if (!tripState.isItineraryProcessed()) {
            log.info("Sending a trip planning request for itinerary creation {}", tripState.request());
            return CHS_STATE_ROUTER_TO_ITINERARY_AGENT;
        }
        if (!tripState.isReviewed()) {
            log.info("Sending a trip planning request for review {}", tripState.request());
            return CHS_STATE_ROUTER_TO_REVIEW_AGENT;
        }
        return CHS_STATE_ROUTER_TO_PLANNING_SCHED;
    }
}
