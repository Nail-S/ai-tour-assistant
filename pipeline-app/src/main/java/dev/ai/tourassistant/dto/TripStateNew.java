package dev.ai.tourassistant.dto;

import java.time.LocalDateTime;

public record TripStateNew(
        LocalDateTime startTime,
        TripRequest request,
        RequestState<ResearchResult> researchState,
        RequestState<BudgetResult> budgetState,
        RequestState<ItineraryResult> itineraryState,
        RequestState<ReviewResult> reviewState
) {
    public static TripStateNew start(TripRequest request) {
        return new TripStateNew(
                LocalDateTime.now(),
                request,
                new RequestState<>(false, null),
                new RequestState<>(false, null),
                new RequestState<>(false, null),
                new RequestState<>(false, null));
    }

    public TripStateNew withResearch(ResearchResult value) {
        return new TripStateNew(
                startTime,
                request,
                new RequestState<>(true, value),
                budgetState,
                itineraryState,
                reviewState
        );
    }

    public TripStateNew withBudget(BudgetResult value) {
        return new TripStateNew(
                startTime,
                request,
                researchState,
                new RequestState<>(true, value),
                itineraryState,
                reviewState
        );
    }

    public TripStateNew withItinerary(ItineraryResult value) {
        return new TripStateNew(
                startTime,
                request,
                researchState,
                budgetState,
                new RequestState<>(true, value),
                reviewState
        );
    }
    public TripStateNew withReview(ReviewResult value) {
        return new TripStateNew(
                startTime,
                request,
                researchState,
                budgetState,
                itineraryState,
                new RequestState<>(true, value)
        );
    }

    public boolean isRessearched() {
        return researchState != null && researchState.processed();
    }

    public ResearchResult research() {
        return isRessearched() ? researchState.response() : null;
    }
    public boolean isBudgetProcessed() {
        return budgetState != null && budgetState.processed();
    }

    public BudgetResult budget() {
        return isBudgetProcessed() ? budgetState().response() : null;
    }

    public boolean withinBudget() {
        return budget() != null && budget().withinBudget();
    }

    public boolean isItineraryProcessed() {
        return itineraryState != null && itineraryState.processed();
    }

    public ItineraryResult itinerary() {
        return isItineraryProcessed() ? itineraryState.response() : null;
    }

    public boolean isReviewed() {
        return reviewState != null && reviewState.processed();
    }

    public ReviewResult review() {
        return isReviewed() ? reviewState.response() : null;
    }

    public  boolean isValidReview() {
        return review() != null && review().valid();
    }
}
