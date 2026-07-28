package lyapanov.route.tracker.routetracker.route.services.implementations;

import lyapanov.route.tracker.routetracker.common.exceptions.ResourceNotFoundException;
import lyapanov.route.tracker.routetracker.route.dto.route.CreateRouteRequest;
import lyapanov.route.tracker.routetracker.route.dto.route.RouteDetailsResponse;
import lyapanov.route.tracker.routetracker.route.dto.route.RouteSummaryResponse;
import lyapanov.route.tracker.routetracker.route.dto.route.UpdateRouteRequest;
import lyapanov.route.tracker.routetracker.route.entities.Route;
import lyapanov.route.tracker.routetracker.route.mappers.RouteMapper;
import lyapanov.route.tracker.routetracker.route.repositories.RouteRepository;
import lyapanov.route.tracker.routetracker.route.services.RouteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class RouteServiceImpl implements RouteService {

    private final RouteRepository routeRepository;
    private final RouteMapper routeMapper;

    public RouteServiceImpl(
            RouteRepository routeRepository,
            RouteMapper routeMapper
    ) {
        this.routeRepository = routeRepository;
        this.routeMapper = routeMapper;
    }

    @Override
    @Transactional
    public RouteDetailsResponse createRoute(
            CreateRouteRequest request
    ) {
        Route route = routeMapper.fromCreateRequest(request);
        Route savedRoute = routeRepository.save(route);

        return routeMapper.toDetailsResponse(savedRoute);
    }

    @Override
    public List<RouteSummaryResponse> getRoutes() {
        return routeRepository.findAllWithDetails()
                .stream()
                .map(routeMapper::toSummaryResponse)
                .toList();
    }

    @Override
    public RouteDetailsResponse getRoute(UUID routeId) {
        Route route = findRouteWithDetails(routeId);

        return routeMapper.toDetailsResponse(route);
    }

    @Override
    @Transactional
    public RouteDetailsResponse updateRoute(
            UUID routeId,
            UpdateRouteRequest request
    ) {
        Route route = findRouteWithDetails(routeId);

        routeMapper.updateBasicFields(route, request);

        route.clearPoints();
        route.removeAnalysis();

        routeRepository.flush();

        routeMapper.mapPoints(request.points())
                .forEach(route::addPoint);

        return routeMapper.toDetailsResponse(route);
    }

    @Override
    @Transactional
    public void deleteRoute(UUID routeId) {
        if (!routeRepository.existsById(routeId)) {
            throw routeNotFound(routeId);
        }

        routeRepository.deleteById(routeId);
    }

    private Route findRouteWithDetails(UUID routeId) {
        return routeRepository.findDetailsById(routeId)
                .orElseThrow(() -> routeNotFound(routeId));
    }

    private ResourceNotFoundException routeNotFound(
            UUID routeId
    ) {
        return new ResourceNotFoundException(
                "Route with ID " + routeId + " was not found"
        );
    }
}