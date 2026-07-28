package lyapanov.route.tracker.routetracker.route.services;

import lyapanov.route.tracker.routetracker.route.dto.route.CreateRouteRequest;
import lyapanov.route.tracker.routetracker.route.dto.route.RouteDetailsResponse;
import lyapanov.route.tracker.routetracker.route.dto.route.RouteSummaryResponse;
import lyapanov.route.tracker.routetracker.route.dto.route.UpdateRouteRequest;

import java.util.List;
import java.util.UUID;

public interface RouteService {

    RouteDetailsResponse createRoute(
            CreateRouteRequest request
    );

    List<RouteSummaryResponse> getRoutes();

    RouteDetailsResponse getRoute(
            UUID routeId
    );

    RouteDetailsResponse updateRoute(
            UUID routeId,
            UpdateRouteRequest request
    );

    void deleteRoute(
            UUID routeId
    );
}