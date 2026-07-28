package lyapanov.route.tracker.routetracker.route.controllers;

import jakarta.validation.Valid;
import lyapanov.route.tracker.routetracker.route.dto.comparison.CompareRoutesRequest;
import lyapanov.route.tracker.routetracker.route.dto.comparison.RouteComparisonResponse;
import lyapanov.route.tracker.routetracker.route.services.RouteComparisonService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/route-comparisons")
public class RouteComparisonController {

    private final RouteComparisonService routeComparisonService;

    public RouteComparisonController(
            RouteComparisonService routeComparisonService
    ) {
        this.routeComparisonService = routeComparisonService;
    }

    @PostMapping
    public ResponseEntity<RouteComparisonResponse> compareRoutes(
            @Valid @RequestBody CompareRoutesRequest request
    ) {
        RouteComparisonResponse comparison =
                routeComparisonService.compareRoutes(request);

        return ResponseEntity.ok(comparison);
    }
}
