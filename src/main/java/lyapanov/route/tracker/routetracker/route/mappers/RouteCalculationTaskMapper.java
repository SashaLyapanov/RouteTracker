package lyapanov.route.tracker.routetracker.route.mappers;

import lyapanov.route.tracker.routetracker.route.dto.calculation.CalculationTaskResponse;
import lyapanov.route.tracker.routetracker.route.entities.RouteCalculationTask;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class RouteCalculationTaskMapper {

    public CalculationTaskResponse toResponse(
            RouteCalculationTask task
    ) {
        UUID resultRouteId = task.getResultRoute() == null
                ? null
                : task.getResultRoute().getId();

        return new CalculationTaskResponse(
                task.getId(),
                task.getStatus(),
                task.getStartX(),
                task.getStartY(),
                task.getFinishX(),
                task.getFinishY(),
                task.getCriterion(),
                task.getProgressPercent(),
                resultRouteId,
                task.getErrorMessage(),
                task.getCreatedAt(),
                task.getStartedAt(),
                task.getCompletedAt()
        );
    }
}