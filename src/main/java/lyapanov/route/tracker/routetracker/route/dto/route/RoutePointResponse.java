package lyapanov.route.tracker.routetracker.route.dto.route;



import lyapanov.route.tracker.routetracker.route.entities.PointType;

import java.time.Instant;
import java.util.UUID;

public record RoutePointResponse(

        UUID id,

        int sequenceNumber,

        double x,

        double y,

        Double height,

        Instant recordedAt,

        PointType pointType,

        String comment

) {
}