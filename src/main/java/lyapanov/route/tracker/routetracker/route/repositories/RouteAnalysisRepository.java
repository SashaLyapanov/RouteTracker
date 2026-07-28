package lyapanov.route.tracker.routetracker.route.repositories;
import lyapanov.route.tracker.routetracker.route.entities.RouteAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RouteAnalysisRepository
        extends JpaRepository<RouteAnalysis, UUID> {

    Optional<RouteAnalysis> findByRouteId(UUID routeId);
}