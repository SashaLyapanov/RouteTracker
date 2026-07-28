package lyapanov.route.tracker.routetracker.route.services;

import lyapanov.route.tracker.routetracker.route.dto.calculation.CalculationTaskResponse;
import lyapanov.route.tracker.routetracker.route.dto.calculation.CreateCalculationTaskRequest;

import java.util.UUID;

public interface RouteCalculationTaskService {

    CalculationTaskResponse createTask(
            CreateCalculationTaskRequest request
    );

    CalculationTaskResponse getTask(
            UUID taskId
    );

    CalculationTaskResponse cancelTask(
            UUID taskId
    );
}
