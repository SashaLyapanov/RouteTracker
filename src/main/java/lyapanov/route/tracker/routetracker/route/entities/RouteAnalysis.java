package lyapanov.route.tracker.routetracker.route.entities;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "route_analyses")
public class RouteAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "route_id",
            nullable = false,
            unique = true
    )
    private Route route;

    @Column(name = "total_distance_meters", nullable = false)
    private double totalDistanceMeters;

    @Column(name = "estimated_duration_seconds")
    private Long estimatedDurationSeconds;

    @Column(name = "average_speed_kmh")
    private Double averageSpeedKmH;

    @Column(name = "point_count", nullable = false)
    private int pointCount;

    @Column(name = "elevation_gain_meters")
    private Double elevationGainMeters;

    @Column(name = "difficulty_score")
    private Double difficultyScore;

    @Column(name = "calculated_at", nullable = false)
    private Instant calculatedAt;

    @Column(name = "algorithm_version", length = 50)
    private String algorithmVersion;

    protected RouteAnalysis() {
        // Требуется JPA.
    }

    public RouteAnalysis(
            double totalDistanceMeters,
            Long estimatedDurationSeconds,
            Double averageSpeedKmH,
            int pointCount,
            Double elevationGainMeters,
            Double difficultyScore,
            String algorithmVersion
    ) {
        setTotalDistanceMeters(totalDistanceMeters);
        setEstimatedDurationSeconds(estimatedDurationSeconds);
        setAverageSpeedKmH(averageSpeedKmH);
        setPointCount(pointCount);
        setElevationGainMeters(elevationGainMeters);
        setDifficultyScore(difficultyScore);
        setAlgorithmVersion(algorithmVersion);
    }

    @PrePersist
    private void prePersist() {
        if (calculatedAt == null) {
            calculatedAt = Instant.now();
        }
    }

    public UUID getId() {
        return id;
    }

    public Route getRoute() {
        return route;
    }

    void setRoute(Route route) {
        if (this.route == route) {
            return;
        }

        this.route = route;

        if (route != null && route.getAnalysis() != this) {
            route.setAnalysis(this);
        }
    }

    public double getTotalDistanceMeters() {
        return totalDistanceMeters;
    }

    public void setTotalDistanceMeters(double totalDistanceMeters) {
        if (totalDistanceMeters < 0) {
            throw new IllegalArgumentException(
                    "Total distance must not be negative"
            );
        }

        this.totalDistanceMeters = totalDistanceMeters;
    }

    public Long getEstimatedDurationSeconds() {
        return estimatedDurationSeconds;
    }

    public void setEstimatedDurationSeconds(
            Long estimatedDurationSeconds
    ) {
        if (estimatedDurationSeconds != null
                && estimatedDurationSeconds < 0) {
            throw new IllegalArgumentException(
                    "Estimated duration must not be negative"
            );
        }

        this.estimatedDurationSeconds = estimatedDurationSeconds;
    }

    public Double getAverageSpeedKmH() {
        return averageSpeedKmH;
    }

    public void setAverageSpeedKmH(Double averageSpeedKmH) {
        if (averageSpeedKmH != null && averageSpeedKmH < 0) {
            throw new IllegalArgumentException(
                    "Average speed must not be negative"
            );
        }

        this.averageSpeedKmH = averageSpeedKmH;
    }

    public int getPointCount() {
        return pointCount;
    }

    public void setPointCount(int pointCount) {
        if (pointCount < 0) {
            throw new IllegalArgumentException(
                    "Point count must not be negative"
            );
        }

        this.pointCount = pointCount;
    }

    public Double getElevationGainMeters() {
        return elevationGainMeters;
    }

    public void setElevationGainMeters(Double elevationGainMeters) {
        if (elevationGainMeters != null && elevationGainMeters < 0) {
            throw new IllegalArgumentException(
                    "Elevation gain must not be negative"
            );
        }

        this.elevationGainMeters = elevationGainMeters;
    }

    public Double getDifficultyScore() {
        return difficultyScore;
    }

    public void setDifficultyScore(Double difficultyScore) {
        if (difficultyScore != null && difficultyScore < 0) {
            throw new IllegalArgumentException(
                    "Difficulty score must not be negative"
            );
        }

        this.difficultyScore = difficultyScore;
    }

    public Instant getCalculatedAt() {
        return calculatedAt;
    }

    public void setCalculatedAt(Instant calculatedAt) {
        this.calculatedAt = Objects.requireNonNull(
                calculatedAt,
                "Calculation time must not be null"
        );
    }

    public String getAlgorithmVersion() {
        return algorithmVersion;
    }

    public void setAlgorithmVersion(String algorithmVersion) {
        this.algorithmVersion = algorithmVersion;
    }
}