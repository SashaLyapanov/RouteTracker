package lyapanov.route.tracker.routetracker.route.services;

import lyapanov.route.tracker.routetracker.route.dto.analysis.RouteAnalysisResponse;

import java.util.UUID;

public interface RouteAnalysisService {

    RouteAnalysisResponse analyzeRoute(
            UUID routeId
    );

    RouteAnalysisResponse getRouteAnalysis(
            UUID routeId
    );
}