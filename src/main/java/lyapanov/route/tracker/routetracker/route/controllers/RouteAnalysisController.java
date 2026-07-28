package lyapanov.route.tracker.routetracker.route.controllers;

import lyapanov.route.tracker.routetracker.route.dto.analysis.RouteAnalysisResponse;
import lyapanov.route.tracker.routetracker.route.services.RouteAnalysisService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/routes/{routeId}/analysis")
public class RouteAnalysisController {

    private final RouteAnalysisService routeAnalysisService;

    public RouteAnalysisController(
            RouteAnalysisService routeAnalysisService
    ) {
        this.routeAnalysisService = routeAnalysisService;
    }

    @PostMapping
    public ResponseEntity<RouteAnalysisResponse> analyzeRoute(
            @PathVariable UUID routeId
    ) {
        RouteAnalysisResponse analysis =
                routeAnalysisService.analyzeRoute(routeId);

        return ResponseEntity.ok(analysis);
    }

    @GetMapping
    public ResponseEntity<RouteAnalysisResponse> getRouteAnalysis(
            @PathVariable UUID routeId
    ) {
        RouteAnalysisResponse analysis =
                routeAnalysisService.getRouteAnalysis(routeId);

        return ResponseEntity.ok(analysis);
    }
}
