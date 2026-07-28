package lyapanov.route.tracker.routetracker.route.calculation;

import lyapanov.route.tracker.routetracker.common.exceptions.ResourceNotFoundException;
import lyapanov.route.tracker.routetracker.route.entities.CalculationStatus;
import lyapanov.route.tracker.routetracker.route.entities.Route;
import lyapanov.route.tracker.routetracker.route.entities.RouteCalculationTask;
import lyapanov.route.tracker.routetracker.route.repositories.RouteCalculationTaskRepository;
import lyapanov.route.tracker.routetracker.route.repositories.RouteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class RouteCalculationLifecycleService {

    private final RouteCalculationTaskRepository taskRepository;
    private final RouteRepository routeRepository;

    public RouteCalculationLifecycleService(
            RouteCalculationTaskRepository taskRepository,
            RouteRepository routeRepository
    ) {
        this.taskRepository = taskRepository;
        this.routeRepository = routeRepository;
    }

    @Transactional(
            propagation = Propagation.REQUIRES_NEW
    )
    public RouteCalculationTask start(UUID taskId) {
        RouteCalculationTask task = findTask(taskId);

        task.start();

        return taskRepository.save(task);
    }

    @Transactional(
            propagation = Propagation.REQUIRES_NEW
    )
    public void updateProgress(
            UUID taskId,
            int progress
    ) {
        RouteCalculationTask task = findTask(taskId);

        if (task.getStatus()
                == CalculationStatus.CANCELLED) {
            return;
        }

        task.updateProgress(progress);
        taskRepository.save(task);
    }

    @Transactional(
            propagation = Propagation.REQUIRES_NEW
    )
    public void complete(
            UUID taskId,
            Route resultRoute
    ) {
        RouteCalculationTask task = findTask(taskId);

        if (task.getStatus()
                == CalculationStatus.CANCELLED) {
            return;
        }

        Route savedRoute = routeRepository.save(resultRoute);

        task.complete(savedRoute);
        taskRepository.save(task);
    }

    @Transactional(
            propagation = Propagation.REQUIRES_NEW
    )
    public void fail(
            UUID taskId,
            String errorMessage
    ) {
        RouteCalculationTask task = findTask(taskId);

        task.fail(errorMessage);
        taskRepository.save(task);
    }

    private RouteCalculationTask findTask(UUID taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Calculation task with ID "
                                        + taskId
                                        + " was not found"
                        )
                );
    }
}