package lyapanov.route.tracker.routetracker.route.services.implementations;

import lyapanov.route.tracker.routetracker.common.exceptions.BusinessRuleException;
import lyapanov.route.tracker.routetracker.common.exceptions.ResourceNotFoundException;
import lyapanov.route.tracker.routetracker.route.calculation.RouteCalculationWorker;
import lyapanov.route.tracker.routetracker.route.dto.calculation.CalculationTaskResponse;
import lyapanov.route.tracker.routetracker.route.dto.calculation.CreateCalculationTaskRequest;
import lyapanov.route.tracker.routetracker.route.entities.CalculationStatus;
import lyapanov.route.tracker.routetracker.route.entities.RouteCalculationTask;
import lyapanov.route.tracker.routetracker.route.mappers.RouteCalculationTaskMapper;
import lyapanov.route.tracker.routetracker.route.repositories.RouteCalculationTaskRepository;
import lyapanov.route.tracker.routetracker.route.services.RouteCalculationTaskService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class RouteCalculationTaskServiceImpl
        implements RouteCalculationTaskService {

    private final RouteCalculationTaskRepository taskRepository;
    private final RouteCalculationTaskMapper taskMapper;
    private final RouteCalculationWorker calculationWorker;

    public RouteCalculationTaskServiceImpl(
            RouteCalculationTaskRepository taskRepository,
            RouteCalculationTaskMapper taskMapper,
            RouteCalculationWorker calculationWorker
    ) {
        this.taskRepository = taskRepository;
        this.taskMapper = taskMapper;
        this.calculationWorker = calculationWorker;
    }

    @Override
    @Transactional
    public CalculationTaskResponse createTask(
            CreateCalculationTaskRequest request
    ) {
        validateEndpoints(request);

        RouteCalculationTask task =
                new RouteCalculationTask(
                        request.startX(),
                        request.startY(),
                        request.finishX(),
                        request.finishY(),
                        request.criterion()
                );

        RouteCalculationTask savedTask =
                taskRepository.saveAndFlush(task);

        calculationWorker.calculate(savedTask.getId());

        return taskMapper.toResponse(savedTask);
    }

    @Override
    public CalculationTaskResponse getTask(UUID taskId) {
        RouteCalculationTask task =
                taskRepository.findWithResultRouteById(taskId)
                        .orElseThrow(() -> taskNotFound(taskId));

        return taskMapper.toResponse(task);
    }

    @Override
    @Transactional
    public CalculationTaskResponse cancelTask(UUID taskId) {
        RouteCalculationTask task = taskRepository.findById(taskId)
                .orElseThrow(() -> taskNotFound(taskId));

        if (task.getStatus() == CalculationStatus.COMPLETED
                || task.getStatus() == CalculationStatus.FAILED
                || task.getStatus() == CalculationStatus.CANCELLED) {
            throw new BusinessRuleException(
                    "Task with status "
                            + task.getStatus()
                            + " cannot be cancelled"
            );
        }

        task.cancel();
        RouteCalculationTask savedTask =
                taskRepository.save(task);

        return taskMapper.toResponse(savedTask);
    }

    private void validateEndpoints(
            CreateCalculationTaskRequest request
    ) {
        boolean samePoint =
                Double.compare(
                        request.startX(),
                        request.finishX()
                ) == 0
                        && Double.compare(
                        request.startY(),
                        request.finishY()
                ) == 0;

        if (samePoint) {
            throw new BusinessRuleException(
                    "Start and finish points must be different"
            );
        }
    }

    private ResourceNotFoundException taskNotFound(
            UUID taskId
    ) {
        return new ResourceNotFoundException(
                "Calculation task with ID "
                        + taskId
                        + " was not found"
        );
    }
}
