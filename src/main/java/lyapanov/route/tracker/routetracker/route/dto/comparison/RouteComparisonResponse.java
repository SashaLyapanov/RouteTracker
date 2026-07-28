package lyapanov.route.tracker.routetracker.route.dto.comparison;

import java.util.UUID;

public record RouteComparisonResponse(

        ComparedRoute firstRoute,

        ComparedRoute secondRoute,

        Double distanceDifferenceMeters,

        Long durationDifferenceSeconds,

        Double averageSpeedDifferenceKmH,

        Double elevationGainDifferenceMeters,

        Double difficultyDifference,

        UUID shorterRouteId,

        UUID fasterRouteId,

        UUID easierRouteId

) {
    public record ComparedRoute(

            UUID routeId,

            String name,

            double totalDistanceMeters,

            Long estimatedDurationSeconds,

            Double averageSpeedKmH,

            Double elevationGainMeters,

            Double difficultyScore

    ) {
    }
}