package lyapanov.route.tracker.routetracker.route.repositories;

import lyapanov.route.tracker.routetracker.route.entities.Route;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RouteRepository extends JpaRepository<Route, UUID> {

    @EntityGraph(attributePaths = {
            "points",
            "analysis"
    })
    @Query("""
            select distinct route
            from Route route
            where route.id = :routeId
            """)
    Optional<Route> findDetailsById(UUID routeId);

    @EntityGraph(attributePaths = {
            "points",
            "analysis"
    })
    @Query("""
            select distinct route
            from Route route
            order by route.createdAt desc
            """)
    List<Route> findAllWithDetails();
}