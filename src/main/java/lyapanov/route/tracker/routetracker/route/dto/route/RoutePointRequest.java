package lyapanov.route.tracker.routetracker.route.dto.route;

import jakarta.validation.constraints.Size;
import lyapanov.route.tracker.routetracker.route.entities.PointType;

import java.time.Instant;

public record RoutePointRequest(

        double x,

        double y,

        Double height,

        Instant recordedAt,

        PointType pointType,

        @Size(
                max = 1000,
                message = "Point comment must contain no more than 1000 characters"
        )
        String comment

) {
}
