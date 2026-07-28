package lyapanov.route.tracker.routetracker.route.calculation;

import lyapanov.route.tracker.routetracker.route.entities.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class RouteCalculationWorker {

    private static final int SEGMENT_COUNT = 10;

    private final RouteCalculationLifecycleService lifecycleService;

    public RouteCalculationWorker(
            RouteCalculationLifecycleService lifecycleService
    ) {
        this.lifecycleService = lifecycleService;
    }

    @Async("routeCalculationExecutor")
    public void calculate(UUID taskId) {
        try {
            RouteCalculationTask task =
                    lifecycleService.start(taskId);

            Route resultRoute = buildRoute(task);

            lifecycleService.complete(
                    taskId,
                    resultRoute
            );
        } catch (Exception exception) {
            try {
                lifecycleService.fail(
                        taskId,
                        safeErrorMessage(exception)
                );
            } catch (Exception ignored) {
                // Здесь позднее добавим логирование.
            }
        }
    }

    private Route buildRoute(
            RouteCalculationTask task
    ) {
        Route route = new Route(
                "Calculated route",
                "Generated using criterion "
                        + task.getCriterion(),
                ActivityType.RUNNING
        );

        for (int index = 0;
             index <= SEGMENT_COUNT;
             index++) {

            double ratio =
                    (double) index / SEGMENT_COUNT;

            double x = interpolate(
                    task.getStartX(),
                    task.getFinishX(),
                    ratio
            );

            double y = interpolate(
                    task.getStartY(),
                    task.getFinishY(),
                    ratio
            );

            double deviation = calculateDeviation(
                    task.getCriterion(),
                    index,
                    ratio
            );

            RoutePoint point = new RoutePoint(
                    x,
                    y + deviation,
                    determinePointType(index)
            );

            route.addPoint(point);

            if (index > 0 && index < SEGMENT_COUNT) {
                lifecycleService.updateProgress(
                        task.getId(),
                        index * 100 / SEGMENT_COUNT
                );
            }
        }

        return route;
    }

    private double interpolate(
            double start,
            double finish,
            double ratio
    ) {
        return start + (finish - start) * ratio;
    }

    private double calculateDeviation(
            RouteCriterion criterion,
            int index,
            double ratio
    ) {
        if (index == 0 || index == SEGMENT_COUNT) {
            return 0;
        }

        return switch (criterion) {
            case SHORTEST -> 0.0;

            case FASTEST ->
                    Math.sin(ratio * Math.PI) * 15.0;

            case SAFEST ->
                    Math.sin(ratio * Math.PI * 2.0) * 25.0;

            case RANDOM_AND_SURPRISE ->
                    ThreadLocalRandom.current()
                            .nextDouble(-50.0, 50.0);
        };
    }

    private PointType determinePointType(int index) {
        if (index == 0) {
            return PointType.START;
        }

        if (index == SEGMENT_COUNT) {
            return PointType.FINISH;
        }

        return PointType.REGULAR;
    }

    private String safeErrorMessage(Exception exception) {
        String message = exception.getMessage();

        if (message == null || message.isBlank()) {
            return exception.getClass().getSimpleName();
        }

        return message.length() <= 1000
                ? message
                : message.substring(0, 1000);
    }
}