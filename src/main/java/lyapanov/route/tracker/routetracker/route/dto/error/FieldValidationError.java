package lyapanov.route.tracker.routetracker.route.dto.error;

public record FieldValidationError(

        String field,

        String message,

        Object rejectedValue

) {
}