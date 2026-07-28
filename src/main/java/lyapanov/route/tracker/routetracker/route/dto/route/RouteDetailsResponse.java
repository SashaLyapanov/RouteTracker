package lyapanov.route.tracker.routetracker.route.dto.route;


import lyapanov.route.tracker.routetracker.route.dto.analysis.RouteAnalysisResponse;
import lyapanov.route.tracker.routetracker.route.entities.ActivityType;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record RouteDetailsResponse(

        UUID id,

        String name,

        String description,

        ActivityType activityType,

        Instant createdAt,

        Instant updatedAt,

        List<RoutePointResponse> points,

        RouteAnalysisResponse analysis

) {
    public RouteDetailsResponse {
        points = points == null
                ? List.of()
                : List.copyOf(points);
    }
}