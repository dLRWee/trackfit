package io.dlrwee.trackfit.targetmuscle.exception;

import java.util.UUID;

public class TargetMuscleInUseException extends RuntimeException {

    public TargetMuscleInUseException() {
        super();
    }

    public TargetMuscleInUseException(UUID id) {
        super(createMessage(id));
    }

    public TargetMuscleInUseException(Throwable cause) {
        super(cause);
    }

    public TargetMuscleInUseException(UUID id, Throwable cause) {
        super(createMessage(id), cause);
    }

    private static String createMessage(UUID id) {
        return "Target muscle with id '%s' is used in Exercise entities and cannot be deleted".formatted(id);
    }
}
