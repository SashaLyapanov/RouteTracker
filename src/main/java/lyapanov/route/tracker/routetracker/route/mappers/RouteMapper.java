package lyapanov.route.tracker.routetracker.route.mappers;

import lyapanov.route.tracker.routetracker.route.dto.route.*;
import lyapanov.route.tracker.routetracker.route.entities.Route;
import lyapanov.route.tracker.routetracker.route.entities.RoutePoint;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RouteMapper {

    private final RouteAnalysisMapper analysisMapper;

    public RouteMapper(RouteAnalysisMapper analysisMapper) {
        this.analysisMapper = analysisMapper;
    }

    public Route fromCreateRequest(
            CreateRouteRequest request
    ) {
        Route route = new Route(
                request.name(),
                request.description(),
                request.activityType()
        );

        request.points()
                .stream()
                .map(this::fromPointRequest)
                .forEach(route::addPoint);

        return route;
    }

    public void updateEntity(
            Route route,
            UpdateRouteRequest request
    ) {
        route.setName(request.name());
        route.setDescription(request.description());
        route.setActivityType(request.activityType());

        route.clearPoints();

        request.points()
                .stream()
                .map(this::fromPointRequest)
                .forEach(route::addPoint);

        // После изменения геометрии старый анализ недостоверен.
        route.removeAnalysis();
    }

    public RouteDetailsResponse toDetailsResponse(
            Route route
    ) {
        List<RoutePointResponse> points = route.getPoints()
                .stream()
                .map(this::toPointResponse)
                .toList();

        return new RouteDetailsResponse(
                route.getId(),
                route.getName(),
                route.getDescription(),
                route.getActivityType(),
                route.getCreatedAt(),
                route.getUpdatedAt(),
                points,
                analysisMapper.toResponse(route.getAnalysis())
        );
    }

    public RouteSummaryResponse toSummaryResponse(
            Route route
    ) {
        Double distance = route.getAnalysis() == null
                ? null
                : route.getAnalysis().getTotalDistanceMeters();

        return new RouteSummaryResponse(
                route.getId(),
                route.getName(),
                route.getDescription(),
                route.getActivityType(),
                route.getPoints().size(),
                distance,
                route.getCreatedAt(),
                route.getUpdatedAt()
        );
    }

    private RoutePoint fromPointRequest(
            RoutePointRequest request
    ) {
        return new RoutePoint(
                request.x(),
                request.y(),
                request.height(),
                request.recordedAt(),
                request.pointType(),
                request.comment()
        );
    }

    private RoutePointResponse toPointResponse(
            RoutePoint point
    ) {
        return new RoutePointResponse(
                point.getId(),
                point.getSequenceNumber(),
                point.getX(),
                point.getY(),
                point.getHeight(),
                point.getRecordedAt(),
                point.getPointType(),
                point.getComment()
        );
    }

    public void updateBasicFields(
            Route route,
            UpdateRouteRequest request
    ) {
        route.setName(request.name());
        route.setDescription(request.description());
        route.setActivityType(request.activityType());
    }

    public List<RoutePoint> mapPoints(
            List<RoutePointRequest> requests
    ) {
        return requests.stream()
                .map(this::fromPointRequest)
                .toList();
    }
}