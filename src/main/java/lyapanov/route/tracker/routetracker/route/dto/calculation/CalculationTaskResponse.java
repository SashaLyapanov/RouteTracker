package lyapanov.route.tracker.routetracker.route.dto.calculation;

import lyapanov.route.tracker.routetracker.route.entities.CalculationStatus;
import lyapanov.route.tracker.routetracker.route.entities.RouteCriterion;

import java.time.Instant;
import java.util.UUID;

public record CalculationTaskResponse(

        UUID id,

        CalculationStatus status,

        double startX,

        double startY,

        double finishX,

        double finishY,

        RouteCriterion criterion,

        int progressPercent,

        UUID resultRouteId,

        String errorMessage,

        Instant createdAt,

        Instant startedAt,

        Instant completedAt

) {
}