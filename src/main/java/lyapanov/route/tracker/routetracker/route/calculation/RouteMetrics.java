package lyapanov.route.tracker.routetracker.route.calculation;

public record RouteMetrics(
        double totalDistanceMeters,
        long estimatedDurationSeconds,
        double averageSpeedKmH,
        int pointCount,
        double elevationGainMeters,
        double difficultyScore
) {
}