package lyapanov.route.tracker.routetracker.route.dto.analysis;

import java.time.Instant;
import java.util.UUID;

public record RouteAnalysisResponse(

        UUID id,

        UUID routeId,

        double totalDistanceMeters,

        Long estimatedDurationSeconds,

        Double averageSpeedKmH,

        int pointCount,

        Double elevationGainMeters,

        Double difficultyScore,

        Instant calculatedAt,

        String algorithmVersion

) {
}