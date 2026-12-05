package io.dlrwee.trackfit.targetmuscle.exception;

import java.util.UUID;

public class TargetMuscleNotFoundException extends RuntimeException {

    public TargetMuscleNotFoundException() {
        super();
    }

    public TargetMuscleNotFoundException(UUID id) {
        super(createMessage(id));
    }

    public TargetMuscleNotFoundException(Throwable cause) {
        super(cause);
    }

    public TargetMuscleNotFoundException(UUID id, Throwable cause) {
        super(createMessage(id), cause);
    }

    private static String createMessage(UUID id) {
        return "Target muscle with id '%s' was not found".formatted(id);
    }
}
