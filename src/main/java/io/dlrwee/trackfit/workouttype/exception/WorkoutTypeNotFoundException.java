package io.dlrwee.trackfit.workouttype.exception;

import java.util.UUID;

public class WorkoutTypeNotFoundException extends RuntimeException {

    public WorkoutTypeNotFoundException() {
        super();
    }

    public WorkoutTypeNotFoundException(UUID id) {
        super(createMessage(id));
    }

    public WorkoutTypeNotFoundException(Throwable cause) {
        super(cause);
    }

    public WorkoutTypeNotFoundException(UUID id, Throwable cause) {
        super(createMessage(id), cause);
    }

    private static String createMessage(UUID id) {
        return "Workout type with id '%s' was not found".formatted(id);
    }
}
