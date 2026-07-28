package lyapanov.route.tracker.routetracker.route.dto.comparison;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CompareRoutesRequest(

        @NotNull(message = "First route ID must be specified")
        UUID firstRouteId,

        @NotNull(message = "Second route ID must be specified")
        UUID secondRouteId

) {
    public CompareRoutesRequest {
        if (firstRouteId != null && firstRouteId.equals(secondRouteId)) {
            throw new IllegalArgumentException(
                    "Two different routes must be selected"
            );
        }
    }
}