package io.dlrwee.trackfit.workouttype.exception;

import java.util.UUID;

public class WorkoutTypeInUseException extends RuntimeException {

    public WorkoutTypeInUseException() {
        super();
    }

    public WorkoutTypeInUseException(UUID id) {
        super(createMessage(id));
    }

    public WorkoutTypeInUseException(Throwable cause) {
        super(cause);
    }

    public WorkoutTypeInUseException(UUID id, Throwable cause) {
        super(createMessage(id), cause);
    }

    private static String createMessage(UUID id) {
        return "Workout type with id '%s' is used in Workout entities and cannot be deleted".formatted(id);
    }
}
