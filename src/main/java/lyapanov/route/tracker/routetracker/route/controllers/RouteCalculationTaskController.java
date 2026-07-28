package lyapanov.route.tracker.routetracker.route.controllers;

import jakarta.validation.Valid;
import lyapanov.route.tracker.routetracker.route.dto.calculation.CalculationTaskResponse;
import lyapanov.route.tracker.routetracker.route.dto.calculation.CreateCalculationTaskRequest;
import lyapanov.route.tracker.routetracker.route.services.RouteCalculationTaskService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/calculation-tasks")
public class RouteCalculationTaskController {

    private final RouteCalculationTaskService calculationTaskService;

    public RouteCalculationTaskController(
            RouteCalculationTaskService calculationTaskService
    ) {
        this.calculationTaskService = calculationTaskService;
    }

    @PostMapping
    public ResponseEntity<CalculationTaskResponse> createTask(
            @Valid @RequestBody CreateCalculationTaskRequest request
    ) {
        CalculationTaskResponse createdTask =
                calculationTaskService.createTask(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{taskId}")
                .buildAndExpand(createdTask.id())
                .toUri();

        return ResponseEntity
                .accepted()
                .location(location)
                .body(createdTask);
    }

    @GetMapping("/{taskId}")
    public ResponseEntity<CalculationTaskResponse> getTask(
            @PathVariable UUID taskId
    ) {
        CalculationTaskResponse task =
                calculationTaskService.getTask(taskId);

        return ResponseEntity.ok(task);
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<CalculationTaskResponse> cancelTask(
            @PathVariable UUID taskId
    ) {
        CalculationTaskResponse cancelledTask =
                calculationTaskService.cancelTask(taskId);

        return ResponseEntity.ok(cancelledTask);
    }
}