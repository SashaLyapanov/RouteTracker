package lyapanov.route.tracker.routetracker.route.dto.route;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lyapanov.route.tracker.routetracker.route.entities.ActivityType;


import java.util.List;

public record UpdateRouteRequest(

        @NotBlank(message = "Route name must not be blank")
        @Size(
                max = 255,
                message = "Route name must contain no more than 255 characters"
        )
        String name,

        @Size(
                max = 5000,
                message = "Route description must contain no more than 5000 characters"
        )
        String description,

        @NotNull(message = "Activity type must be specified")
        ActivityType activityType,

        @NotNull(message = "Route points must be specified")
        @Size(
                min = 2,
                message = "Route must contain at least two points"
        )
        List<@Valid RoutePointRequest> points

) {
}