package lyapanov.route.tracker.routetracker.route.services;

import lyapanov.route.tracker.routetracker.route.dto.comparison.CompareRoutesRequest;
import lyapanov.route.tracker.routetracker.route.dto.comparison.RouteComparisonResponse;

public interface RouteComparisonService {

    RouteComparisonResponse compareRoutes(
            CompareRoutesRequest request
    );
}
