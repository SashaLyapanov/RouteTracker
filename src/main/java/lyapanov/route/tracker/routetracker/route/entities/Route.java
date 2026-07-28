package lyapanov.route.tracker.routetracker.route.entities;


import jakarta.persistence.*;

import java.time.Instant;
import java.util.*;

@Entity
@Table(name = "routes")
public class Route {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "activity_type", nullable = false, length = 50)
    private ActivityType activityType;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @OneToMany(
            mappedBy = "route",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @OrderBy("sequenceNumber ASC")
    private List<RoutePoint> points = new ArrayList<>();

    @OneToOne(
            mappedBy = "route",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private RouteAnalysis analysis;

    protected Route() {
        // Требуется JPA.
    }

    public Route(
            String name,
            String description,
            ActivityType activityType
    ) {
        this.name = requireNotBlank(name, "Route name must not be blank");
        this.description = description;
        this.activityType = Objects.requireNonNull(
                activityType,
                "Activity type must not be null"
        );
    }

    @PrePersist
    private void prePersist() {
        Instant now = Instant.now();

        if (createdAt == null) {
            createdAt = now;
        }

        updatedAt = now;
    }

    @PreUpdate
    private void preUpdate() {
        updatedAt = Instant.now();
    }

    public void addPoint(RoutePoint point) {
        Objects.requireNonNull(
                point,
                "Route point must not be null"
        );

        point.setRoute(this);
        point.setSequenceNumber(points.size());

        points.add(point);
    }

    public void addPoint(int index, RoutePoint point) {
        Objects.requireNonNull(point, "Point must not be null");

        if (index < 0 || index > points.size()) {
            throw new IndexOutOfBoundsException(
                    "Point index must be between 0 and " + points.size()
            );
        }

        point.setRoute(this);
        points.add(index, point);
        normalizePointSequence();
    }

    public void removePoint(RoutePoint point) {
        if (point == null) {
            return;
        }

        if (points.remove(point)) {
            point.setRoute(null);
            normalizePointSequence();
        }
    }

    public boolean removePoint(UUID pointId) {
        if (pointId == null) {
            return false;
        }

        RoutePoint point = points.stream()
                .filter(currentPoint -> pointId.equals(currentPoint.getId()))
                .findFirst()
                .orElse(null);

        if (point == null) {
            return false;
        }

        removePoint(point);
        return true;
    }

    public void clearPoints() {
        for (RoutePoint point : new ArrayList<>(points)) {
            removePoint(point);
        }
    }

    private void normalizePointSequence() {
        for (int index = 0; index < points.size(); index++) {
            points.get(index).setSequenceNumber(index);
        }
    }

    public void setAnalysis(RouteAnalysis analysis) {
        if (this.analysis == analysis) {
            return;
        }

        if (this.analysis != null) {
            RouteAnalysis previousAnalysis = this.analysis;
            this.analysis = null;
            previousAnalysis.setRoute(null);
        }

        this.analysis = analysis;

        if (analysis != null && analysis.getRoute() != this) {
            analysis.setRoute(this);
        }
    }

    public void removeAnalysis() {
        setAnalysis(null);
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = requireNotBlank(
                name,
                "Route name must not be blank"
        );
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ActivityType getActivityType() {
        return activityType;
    }

    public void setActivityType(ActivityType activityType) {
        this.activityType = Objects.requireNonNull(
                activityType,
                "Activity type must not be null"
        );
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public List<RoutePoint> getPoints() {
        return Collections.unmodifiableList(points);
    }

    public RouteAnalysis getAnalysis() {
        return analysis;
    }

    private static String requireNotBlank(
            String value,
            String message
    ) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }

        return value.trim();
    }
}
