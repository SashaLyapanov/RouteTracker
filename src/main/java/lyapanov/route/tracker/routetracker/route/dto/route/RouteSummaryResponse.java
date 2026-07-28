package lyapanov.route.tracker.routetracker.route.dto.route;

import lyapanov.route.tracker.routetracker.route.entities.ActivityType;

import java.time.Instant;
import java.util.UUID;

public record RouteSummaryResponse(

        UUID id,

        String name,

        String description,

        ActivityType activityType,

        int pointCount,

        Double totalDistanceMeters,

        Instant createdAt,

        Instant updatedAt

) {
}