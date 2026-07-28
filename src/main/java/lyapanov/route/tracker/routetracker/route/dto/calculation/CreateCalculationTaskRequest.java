package lyapanov.route.tracker.routetracker.route.dto.calculation;

import jakarta.validation.constraints.NotNull;
import lyapanov.route.tracker.routetracker.route.entities.RouteCriterion;

public record CreateCalculationTaskRequest(

        double startX,

        double startY,

        double finishX,

        double finishY,

        @NotNull(message = "Route criterion must be specified")
        RouteCriterion criterion

) {
}