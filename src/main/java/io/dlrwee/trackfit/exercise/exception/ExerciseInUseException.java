package io.dlrwee.trackfit.exercise.exception;

import java.util.UUID;

public class ExerciseInUseException extends RuntimeException {

    public ExerciseInUseException() {
        super();
    }

    public ExerciseInUseException(UUID id) {
        super(createMessage(id));
    }

    public ExerciseInUseException(Throwable cause) {
        super(cause);
    }

    public ExerciseInUseException(UUID id, Throwable cause) {
        super(createMessage(id), cause);
    }

    private static String createMessage(UUID id) {
        return "Exercise with id '%s' is used in WorkingSet entities and cannot be deleted".formatted(id);
    }
}
