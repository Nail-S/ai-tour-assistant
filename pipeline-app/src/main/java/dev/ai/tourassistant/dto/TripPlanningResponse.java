package dev.ai.tourassistant.dto;

public record TripPlanningResponse(
        TripRequest request,
        ResearchResult research,
        BudgetResult budget,
        ItineraryResult itinerary,
        ReviewResult review,
        String status
) {
    public TripPlanningResponse(TripState tripState) {
        String reviewStatus = tripState.isValidReview() ? "COMPLETED" : "REVIEW_FAILED";
        this(
                tripState.request(),
                tripState.research(),
                tripState.budget(),
                tripState.itinerary(),
                tripState.review(),
                reviewStatus
        );
    }
}
