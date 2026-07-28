package lyapanov.route.tracker.routetracker.route.mappers;

import lyapanov.route.tracker.routetracker.route.dto.analysis.RouteAnalysisResponse;
import lyapanov.route.tracker.routetracker.route.entities.RouteAnalysis;
import org.springframework.stereotype.Component;

@Component
public class RouteAnalysisMapper {

    public RouteAnalysisResponse toResponse(
            RouteAnalysis analysis
    ) {
        if (analysis == null) {
            return null;
        }

        return new RouteAnalysisResponse(
                analysis.getId(),
                analysis.getRoute().getId(),
                analysis.getTotalDistanceMeters(),
                analysis.getEstimatedDurationSeconds(),
                analysis.getAverageSpeedKmH(),
                analysis.getPointCount(),
                analysis.getElevationGainMeters(),
                analysis.getDifficultyScore(),
                analysis.getCalculatedAt(),
                analysis.getAlgorithmVersion()
        );
    }
}