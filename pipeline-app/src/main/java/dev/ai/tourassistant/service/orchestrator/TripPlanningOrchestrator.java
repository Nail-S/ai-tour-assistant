package dev.ai.tourassistant.service.orchestrator;

import dev.ai.tourassistant.dto.ReviewResult;
import dev.ai.tourassistant.dto.TripPlanningResponse;
import dev.ai.tourassistant.dto.TripRequest;
import dev.ai.tourassistant.dto.TripStateNew;
import lombok.extern.slf4j.Slf4j;
import org.springframework.integration.annotation.MessageEndpoint;
import org.springframework.integration.annotation.ServiceActivator;

import java.time.LocalDateTime;
import java.util.List;

import static dev.ai.tourassistant.configuration.ChannelsConfiguration.*;
import static java.time.temporal.ChronoUnit.MILLIS;

@Slf4j
@MessageEndpoint
public class TripPlanningOrchestrator {
    @ServiceActivator(
            inputChannel = CHS_INPUT_TO_PLANNING_SCHED,
            outputChannel = CHS_PLANNING_STATE_TO_STATE_ROUTER
    )
    public TripStateNew initPlanningTask(TripRequest request) {
        log.info(
                "Trip planning workflow started: destination={}, days={}",
                request.destination(),
                request.numberOfDays()
        );
        return TripStateNew.start(request);
    }

    @ServiceActivator(
            inputChannel = CHS_STATE_ROUTER_TO_PLANNING_SCHED,
            outputChannel = CHS_PLANNING_SCHED_OUTPUT
    )
    public TripPlanningResponse processResponse(TripStateNew tripState) {
        TripRequest request = tripState.request();
        long totalExecutionTime = MILLIS.between(LocalDateTime.now(), tripState.startTime());

        log.info(
                "Trip planning workflow completed: "
                        + "destination={}, executionTimeMs={}, valid={}",
                request.destination(),
                totalExecutionTime,
                tripState.isValidReview()
        );

        if (tripState.withinBudget()) {
            return new TripPlanningResponse(tripState);
        }
        log.warn(
                "Trip exceeds budgetState: requestedBudget={}, estimatedCost={} ",
                request.budget(),
                tripState.budget().totalCost()
        );

        ReviewResult review = new ReviewResult(
                false,
                "The proposed trip exceeds the available budgetState.",
                List.of(
                        "Estimated trip cost is higher than "
                                + "the requested budgetState."
                ),
                List.of(
                        "Reduce accommodation cost",
                        "Remove lower-priority activities",
                        "Use public transport"
                )
        );
        return new TripPlanningResponse(
                request,
                tripState.research(),
                tripState.budget(),
                null,
                review,
                "BUDGET_EXCEEDED"
        );
    }
}
