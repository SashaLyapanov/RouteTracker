package lyapanov.route.tracker.routetracker.route.dto.error;

import java.time.Instant;
import java.util.List;

public record ApiErrorResponse(

        Instant timestamp,

        int status,

        String error,

        String message,

        String path,

        List<FieldValidationError> validationErrors

) {
    public ApiErrorResponse {
        timestamp = timestamp == null
                ? Instant.now()
                : timestamp;

        validationErrors = validationErrors == null
                ? List.of()
                : List.copyOf(validationErrors);
    }

    public static ApiErrorResponse of(
            int status,
            String error,
            String message,
            String path
    ) {
        return new ApiErrorResponse(
                Instant.now(),
                status,
                error,
                message,
                path,
                List.of()
        );
    }
}