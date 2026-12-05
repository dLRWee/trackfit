package io.dlrwee.trackfit.exercise.exception;

import java.util.UUID;

public class ExerciseNotFoundException extends RuntimeException {

    public ExerciseNotFoundException() {
        super();
    }

    public ExerciseNotFoundException(UUID id) {
        super(createMessage(id));
    }

    public ExerciseNotFoundException(Throwable cause) {
        super(cause);
    }

    public ExerciseNotFoundException(UUID id, Throwable cause) {
        super(createMessage(id), cause);
    }

    private static String createMessage(UUID id) {
        return "Exercise with id '%s' was not found".formatted(id);
    }
}
