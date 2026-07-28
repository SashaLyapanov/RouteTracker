package lyapanov.route.tracker.routetracker.route.services.implementations;
import lyapanov.route.tracker.routetracker.common.exceptions.BusinessRuleException;
import lyapanov.route.tracker.routetracker.common.exceptions.ResourceNotFoundException;
import lyapanov.route.tracker.routetracker.route.calculation.RouteMetrics;
import lyapanov.route.tracker.routetracker.route.calculation.RouteMetricsCalculator;
import lyapanov.route.tracker.routetracker.route.dto.analysis.RouteAnalysisResponse;
import lyapanov.route.tracker.routetracker.route.entities.Route;
import lyapanov.route.tracker.routetracker.route.entities.RouteAnalysis;
import lyapanov.route.tracker.routetracker.route.mappers.RouteAnalysisMapper;
import lyapanov.route.tracker.routetracker.route.repositories.RouteAnalysisRepository;
import lyapanov.route.tracker.routetracker.route.repositories.RouteRepository;
import lyapanov.route.tracker.routetracker.route.services.RouteAnalysisService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class RouteAnalysisServiceImpl
        implements RouteAnalysisService {

    private static final String ALGORITHM_VERSION = "1.0";

    private final RouteRepository routeRepository;
    private final RouteAnalysisRepository analysisRepository;
    private final RouteMetricsCalculator metricsCalculator;
    private final RouteAnalysisMapper analysisMapper;

    public RouteAnalysisServiceImpl(
            RouteRepository routeRepository,
            RouteAnalysisRepository analysisRepository,
            RouteMetricsCalculator metricsCalculator,
            RouteAnalysisMapper analysisMapper
    ) {
        this.routeRepository = routeRepository;
        this.analysisRepository = analysisRepository;
        this.metricsCalculator = metricsCalculator;
        this.analysisMapper = analysisMapper;
    }

    @Override
    @Transactional
    public RouteAnalysisResponse analyzeRoute(UUID routeId) {
        Route route = routeRepository.findDetailsById(routeId)
                .orElseThrow(() -> routeNotFound(routeId));

        if (route.getPoints().size() < 2) {
            throw new BusinessRuleException(
                    "Route must contain at least two points"
            );
        }

        RouteMetrics metrics = metricsCalculator.calculate(route);

        RouteAnalysis analysis = route.getAnalysis();

        if (analysis == null) {
            analysis = new RouteAnalysis(
                    metrics.totalDistanceMeters(),
                    metrics.estimatedDurationSeconds(),
                    metrics.averageSpeedKmH(),
                    metrics.pointCount(),
                    metrics.elevationGainMeters(),
                    metrics.difficultyScore(),
                    ALGORITHM_VERSION
            );

            route.setAnalysis(analysis);
        } else {
            updateAnalysis(analysis, metrics);
        }

        analysis.setCalculatedAt(Instant.now());
        analysis.setAlgorithmVersion(ALGORITHM_VERSION);

        RouteAnalysis savedAnalysis =
                analysisRepository.save(analysis);

        return analysisMapper.toResponse(savedAnalysis);
    }

    @Override
    public RouteAnalysisResponse getRouteAnalysis(
            UUID routeId
    ) {
        if (!routeRepository.existsById(routeId)) {
            throw routeNotFound(routeId);
        }

        RouteAnalysis analysis =
                analysisRepository.findByRouteId(routeId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Analysis for route with ID "
                                                + routeId
                                                + " was not found"
                                )
                        );

        return analysisMapper.toResponse(analysis);
    }

    private void updateAnalysis(
            RouteAnalysis analysis,
            RouteMetrics metrics
    ) {
        analysis.setTotalDistanceMeters(
                metrics.totalDistanceMeters()
        );
        analysis.setEstimatedDurationSeconds(
                metrics.estimatedDurationSeconds()
        );
        analysis.setAverageSpeedKmH(
                metrics.averageSpeedKmH()
        );
        analysis.setPointCount(
                metrics.pointCount()
        );
        analysis.setElevationGainMeters(
                metrics.elevationGainMeters()
        );
        analysis.setDifficultyScore(
                metrics.difficultyScore()
        );
    }

    private ResourceNotFoundException routeNotFound(
            UUID routeId
    ) {
        return new ResourceNotFoundException(
                "Route with ID " + routeId + " was not found"
        );
    }
}
