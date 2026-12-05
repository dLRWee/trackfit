package io.dlrwee.trackfit.workout.exception;

import java.util.UUID;

public class WorkoutNotFoundException extends RuntimeException {

    public WorkoutNotFoundException() {
        super();
    }

    public WorkoutNotFoundException(UUID id) {
        super(createMessage(id));
    }

    public WorkoutNotFoundException(Throwable cause) {
        super(cause);
    }

    public WorkoutNotFoundException(UUID id, Throwable cause) {
        super(createMessage(id), cause);
    }

    private static String createMessage(UUID id) {
        return "Workout with id '%s' was not found".formatted(id);
    }
}
