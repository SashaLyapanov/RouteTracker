package lyapanov.route.tracker.routetracker.route.calculation;

import lyapanov.route.tracker.routetracker.route.entities.ActivityType;
import lyapanov.route.tracker.routetracker.route.entities.Route;
import lyapanov.route.tracker.routetracker.route.entities.RoutePoint;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RouteMetricsCalculator {

    private static final double RUNNING_SPEED_KMH = 10.0;
    private static final double CYCLING_SPEED_KMH = 20.0;

    public RouteMetrics calculate(Route route) {
        List<RoutePoint> points = route.getPoints();

        double totalDistance = calculateDistance(points);
        double elevationGain = calculateElevationGain(points);

        double averageSpeed = switch (route.getActivityType()) {
            case RUNNING -> RUNNING_SPEED_KMH;
            case CYCLING -> CYCLING_SPEED_KMH;
        };

        long durationSeconds = calculateDurationSeconds(
                totalDistance,
                averageSpeed
        );

        double difficulty = calculateDifficulty(
                totalDistance,
                elevationGain,
                route.getActivityType()
        );

        return new RouteMetrics(
                totalDistance,
                durationSeconds,
                averageSpeed,
                points.size(),
                elevationGain,
                difficulty
        );
    }

    private double calculateDistance(List<RoutePoint> points) {
        double distance = 0.0;

        for (int index = 1; index < points.size(); index++) {
            RoutePoint previous = points.get(index - 1);
            RoutePoint current = points.get(index);

            double deltaX = current.getX() - previous.getX();
            double deltaY = current.getY() - previous.getY();

            distance += Math.hypot(deltaX, deltaY);
        }

        return distance;
    }

    private double calculateElevationGain(List<RoutePoint> points) {
        double elevationGain = 0.0;

        for (int index = 1; index < points.size(); index++) {
            Double previousHeight = points.get(index - 1).getHeight();
            Double currentHeight = points.get(index).getHeight();

            if (previousHeight == null || currentHeight == null) {
                continue;
            }

            double difference = currentHeight - previousHeight;

            if (difference > 0) {
                elevationGain += difference;
            }
        }

        return elevationGain;
    }

    private long calculateDurationSeconds(
            double distanceMeters,
            double averageSpeedKmH
    ) {
        if (distanceMeters == 0 || averageSpeedKmH == 0) {
            return 0;
        }

        double speedMetersPerSecond =
                averageSpeedKmH * 1000.0 / 3600.0;

        return Math.round(distanceMeters / speedMetersPerSecond);
    }

    private double calculateDifficulty(
            double distanceMeters,
            double elevationGainMeters,
            ActivityType activityType
    ) {
        double distanceKilometers = distanceMeters / 1000.0;

        double activityCoefficient = switch (activityType) {
            case RUNNING -> 1.2;
            case CYCLING -> 0.8;
        };

        double rawScore =
                distanceKilometers * activityCoefficient
                        + elevationGainMeters / 100.0;

        return Math.round(rawScore * 100.0) / 100.0;
    }
}