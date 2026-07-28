package lyapanov.route.tracker.routetracker.route.services.implementations;

import lyapanov.route.tracker.routetracker.common.exceptions.BusinessRuleException;
import lyapanov.route.tracker.routetracker.common.exceptions.ResourceNotFoundException;
import lyapanov.route.tracker.routetracker.route.calculation.RouteMetrics;
import lyapanov.route.tracker.routetracker.route.calculation.RouteMetricsCalculator;
import lyapanov.route.tracker.routetracker.route.dto.comparison.CompareRoutesRequest;
import lyapanov.route.tracker.routetracker.route.dto.comparison.RouteComparisonResponse;
import lyapanov.route.tracker.routetracker.route.entities.Route;
import lyapanov.route.tracker.routetracker.route.repositories.RouteRepository;
import lyapanov.route.tracker.routetracker.route.services.RouteComparisonService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class RouteComparisonServiceImpl
        implements RouteComparisonService {

    private final RouteRepository routeRepository;
    private final RouteMetricsCalculator metricsCalculator;

    public RouteComparisonServiceImpl(
            RouteRepository routeRepository,
            RouteMetricsCalculator metricsCalculator
    ) {
        this.routeRepository = routeRepository;
        this.metricsCalculator = metricsCalculator;
    }

    @Override
    public RouteComparisonResponse compareRoutes(
            CompareRoutesRequest request
    ) {
        if (request.firstRouteId().equals(
                request.secondRouteId()
        )) {
            throw new BusinessRuleException(
                    "Two different routes must be selected"
            );
        }

        Route firstRoute = findRoute(
                request.firstRouteId()
        );
        Route secondRoute = findRoute(
                request.secondRouteId()
        );

        RouteMetrics firstMetrics =
                metricsCalculator.calculate(firstRoute);
        RouteMetrics secondMetrics =
                metricsCalculator.calculate(secondRoute);

        return new RouteComparisonResponse(
                toComparedRoute(firstRoute, firstMetrics),
                toComparedRoute(secondRoute, secondMetrics),

                absoluteDifference(
                        firstMetrics.totalDistanceMeters(),
                        secondMetrics.totalDistanceMeters()
                ),
                absoluteDifference(
                        firstMetrics.estimatedDurationSeconds(),
                        secondMetrics.estimatedDurationSeconds()
                ),
                absoluteDifference(
                        firstMetrics.averageSpeedKmH(),
                        secondMetrics.averageSpeedKmH()
                ),
                absoluteDifference(
                        firstMetrics.elevationGainMeters(),
                        secondMetrics.elevationGainMeters()
                ),
                absoluteDifference(
                        firstMetrics.difficultyScore(),
                        secondMetrics.difficultyScore()
                ),

                smallerRouteId(
                        firstRoute,
                        firstMetrics.totalDistanceMeters(),
                        secondRoute,
                        secondMetrics.totalDistanceMeters()
                ),
                smallerRouteId(
                        firstRoute,
                        firstMetrics.estimatedDurationSeconds(),
                        secondRoute,
                        secondMetrics.estimatedDurationSeconds()
                ),
                smallerRouteId(
                        firstRoute,
                        firstMetrics.difficultyScore(),
                        secondRoute,
                        secondMetrics.difficultyScore()
                )
        );
    }

    private RouteComparisonResponse.ComparedRoute toComparedRoute(
            Route route,
            RouteMetrics metrics
    ) {
        return new RouteComparisonResponse.ComparedRoute(
                route.getId(),
                route.getName(),
                metrics.totalDistanceMeters(),
                metrics.estimatedDurationSeconds(),
                metrics.averageSpeedKmH(),
                metrics.elevationGainMeters(),
                metrics.difficultyScore()
        );
    }

    private Route findRoute(UUID routeId) {
        return routeRepository.findDetailsById(routeId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Route with ID "
                                        + routeId
                                        + " was not found"
                        )
                );
    }

    private double absoluteDifference(
            double first,
            double second
    ) {
        return Math.abs(first - second);
    }

    private long absoluteDifference(
            long first,
            long second
    ) {
        return Math.abs(first - second);
    }

    private UUID smallerRouteId(
            Route firstRoute,
            double firstValue,
            Route secondRoute,
            double secondValue
    ) {
        if (Double.compare(firstValue, secondValue) == 0) {
            return null;
        }

        return firstValue < secondValue
                ? firstRoute.getId()
                : secondRoute.getId();
    }

    private UUID smallerRouteId(
            Route firstRoute,
            long firstValue,
            Route secondRoute,
            long secondValue
    ) {
        if (firstValue == secondValue) {
            return null;
        }

        return firstValue < secondValue
                ? firstRoute.getId()
                : secondRoute.getId();
    }
}