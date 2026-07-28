package lyapanov.route.tracker.routetracker.route.entities;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "route_points",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_route_point_sequence",
                        columnNames = {
                                "route_id",
                                "sequence_number"
                        }
                )
        }
)
public class RoutePoint {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "route_id",
            nullable = false
    )
    private Route route;

    @Column(name = "sequence_number", nullable = false)
    private int sequenceNumber;

    @Column(name = "x", nullable = false)
    private double x;

    @Column(name = "y", nullable = false)
    private double y;

    @Column(name = "height")
    private Double height;

    @Column(name = "recorded_at")
    private Instant recordedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "point_type", length = 50)
    private PointType pointType;

    @Column(name = "comment", columnDefinition = "TEXT")
    private String comment;

    protected RoutePoint() {
        // Требуется JPA.
    }

    public RoutePoint(
            double x,
            double y,
            PointType pointType
    ) {
        this.x = x;
        this.y = y;
        this.pointType = pointType;
    }

    public RoutePoint(
            double x,
            double y,
            Double height,
            Instant recordedAt,
            PointType pointType,
            String comment
    ) {
        this.x = x;
        this.y = y;
        this.height = height;
        this.recordedAt = recordedAt;
        this.pointType = pointType;
        this.comment = comment;
    }

    public void moveTo(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public UUID getId() {
        return id;
    }

    public Route getRoute() {
        return route;
    }

    void setRoute(Route route) {
        this.route = route;
    }

    public int getSequenceNumber() {
        return sequenceNumber;
    }

    void setSequenceNumber(int sequenceNumber) {
        if (sequenceNumber < 0) {
            throw new IllegalArgumentException(
                    "Sequence number must not be negative"
            );
        }

        this.sequenceNumber = sequenceNumber;
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public Double getHeight() {
        return height;
    }

    public void setHeight(Double height) {
        this.height = height;
    }

    public Instant getRecordedAt() {
        return recordedAt;
    }

    public void setRecordedAt(Instant recordedAt) {
        this.recordedAt = recordedAt;
    }

    public PointType getPointType() {
        return pointType;
    }

    public void setPointType(PointType pointType) {
        this.pointType = pointType;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
