package lyapanov.route.tracker.routetracker.route.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "route_calculation_tasks")
public class RouteCalculationTask {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private CalculationStatus status;

    @Column(name = "start_x", nullable = false)
    private double startX;

    @Column(name = "start_y", nullable = false)
    private double startY;

    @Column(name = "finish_x", nullable = false)
    private double finishX;

    @Column(name = "finish_y", nullable = false)
    private double finishY;

    @Enumerated(EnumType.STRING)
    @Column(name = "criterion", nullable = false, length = 50)
    private RouteCriterion criterion;

    @Column(name = "progress_percent", nullable = false)
    private int progressPercent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "result_route_id")
    private Route resultRoute;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    protected RouteCalculationTask() {
        // Требуется JPA.
    }

    public RouteCalculationTask(
            double startX,
            double startY,
            double finishX,
            double finishY,
            RouteCriterion criterion
    ) {
        this.startX = startX;
        this.startY = startY;
        this.finishX = finishX;
        this.finishY = finishY;
        this.criterion = Objects.requireNonNull(
                criterion,
                "Route criterion must not be null"
        );
        this.status = CalculationStatus.PENDING;
        this.progressPercent = 0;
    }

    @PrePersist
    private void prePersist() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }

        if (status == null) {
            status = CalculationStatus.PENDING;
        }
    }

    public void start() {
        requireStatus(CalculationStatus.PENDING);

        status = CalculationStatus.RUNNING;
        progressPercent = 0;
        startedAt = Instant.now();
        completedAt = null;
        errorMessage = null;
        resultRoute = null;
    }

    public void updateProgress(int progressPercent) {
        if (status != CalculationStatus.RUNNING) {
            throw new IllegalStateException(
                    "Progress can only be updated for a running task"
            );
        }

        if (progressPercent < 0 || progressPercent > 100) {
            throw new IllegalArgumentException(
                    "Progress must be between 0 and 100"
            );
        }

        this.progressPercent = progressPercent;
    }

    public void complete(Route resultRoute) {
        if (status != CalculationStatus.RUNNING) {
            throw new IllegalStateException(
                    "Only a running task can be completed"
            );
        }

        this.resultRoute = Objects.requireNonNull(
                resultRoute,
                "Result route must not be null"
        );
        this.status = CalculationStatus.COMPLETED;
        this.progressPercent = 100;
        this.completedAt = Instant.now();
        this.errorMessage = null;
    }

    public void fail(String errorMessage) {
        if (status != CalculationStatus.PENDING
                && status != CalculationStatus.RUNNING) {
            throw new IllegalStateException(
                    "Only pending or running task can fail"
            );
        }

        if (errorMessage == null || errorMessage.isBlank()) {
            throw new IllegalArgumentException(
                    "Error message must not be blank"
            );
        }

        this.status = CalculationStatus.FAILED;
        this.errorMessage = errorMessage.trim();
        this.completedAt = Instant.now();
        this.resultRoute = null;
    }

    public void cancel() {
        if (status != CalculationStatus.PENDING
                && status != CalculationStatus.RUNNING) {
            throw new IllegalStateException(
                    "Only pending or running task can be cancelled"
            );
        }

        this.status = CalculationStatus.CANCELLED;
        this.completedAt = Instant.now();
        this.resultRoute = null;
    }

    private void requireStatus(CalculationStatus expectedStatus) {
        if (status != expectedStatus) {
            throw new IllegalStateException(
                    "Expected task status " + expectedStatus
                            + ", but actual status is " + status
            );
        }
    }

    public UUID getId() {
        return id;
    }

    public CalculationStatus getStatus() {
        return status;
    }

    public double getStartX() {
        return startX;
    }

    public void setStartX(double startX) {
        ensureNotFinished();
        this.startX = startX;
    }

    public double getStartY() {
        return startY;
    }

    public void setStartY(double startY) {
        ensureNotFinished();
        this.startY = startY;
    }

    public double getFinishX() {
        return finishX;
    }

    public void setFinishX(double finishX) {
        ensureNotFinished();
        this.finishX = finishX;
    }

    public double getFinishY() {
        return finishY;
    }

    public void setFinishY(double finishY) {
        ensureNotFinished();
        this.finishY = finishY;
    }

    public RouteCriterion getCriterion() {
        return criterion;
    }

    public void setCriterion(RouteCriterion criterion) {
        ensureNotFinished();

        this.criterion = Objects.requireNonNull(
                criterion,
                "Route criterion must not be null"
        );
    }

    public int getProgressPercent() {
        return progressPercent;
    }

    public Route getResultRoute() {
        return resultRoute;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    private void ensureNotFinished() {
        if (status == CalculationStatus.COMPLETED
                || status == CalculationStatus.FAILED
                || status == CalculationStatus.CANCELLED) {
            throw new IllegalStateException(
                    "Finished task cannot be modified"
            );
        }
    }
}