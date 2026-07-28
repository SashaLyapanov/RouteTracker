package lyapanov.route.tracker.routetracker.route.controllers;

import jakarta.validation.Valid;
import lyapanov.route.tracker.routetracker.route.dto.route.CreateRouteRequest;
import lyapanov.route.tracker.routetracker.route.dto.route.RouteDetailsResponse;
import lyapanov.route.tracker.routetracker.route.dto.route.RouteSummaryResponse;
import lyapanov.route.tracker.routetracker.route.dto.route.UpdateRouteRequest;
import lyapanov.route.tracker.routetracker.route.services.RouteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;


import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/routes")
public class RouteController {

    private final RouteService routeService;

    public RouteController(RouteService routeService) {
        this.routeService = routeService;
    }

    @PostMapping
    public ResponseEntity<RouteDetailsResponse> createRoute(
            @Valid @RequestBody CreateRouteRequest request
    ) {
        RouteDetailsResponse createdRoute =
                routeService.createRoute(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{routeId}")
                .buildAndExpand(createdRoute.id())
                .toUri();

        return ResponseEntity
                .created(location)
                .body(createdRoute);
    }

    @GetMapping
    public ResponseEntity<List<RouteSummaryResponse>> getRoutes() {
        List<RouteSummaryResponse> routes =
                routeService.getRoutes();

        return ResponseEntity.ok(routes);
    }

    @GetMapping("/{routeId}")
    public ResponseEntity<RouteDetailsResponse> getRoute(
            @PathVariable UUID routeId
    ) {
        RouteDetailsResponse route =
                routeService.getRoute(routeId);

        return ResponseEntity.ok(route);
    }

    @PutMapping("/{routeId}")
    public ResponseEntity<RouteDetailsResponse> updateRoute(
            @PathVariable UUID routeId,
            @Valid @RequestBody UpdateRouteRequest request
    ) {
        RouteDetailsResponse updatedRoute =
                routeService.updateRoute(routeId, request);

        return ResponseEntity.ok(updatedRoute);
    }

    @DeleteMapping("/{routeId}")
    public ResponseEntity<Void> deleteRoute(
            @PathVariable UUID routeId
    ) {
        routeService.deleteRoute(routeId);

        return ResponseEntity.noContent().build();
    }
}
