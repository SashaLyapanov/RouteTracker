package lyapanov.route.tracker.routetracker.route.repositories;

import lyapanov.route.tracker.routetracker.route.entities.RouteCalculationTask;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RouteCalculationTaskRepository
        extends JpaRepository<RouteCalculationTask, UUID> {

    @EntityGraph(attributePaths = "resultRoute")
    Optional<RouteCalculationTask> findWithResultRouteById(UUID id);
}