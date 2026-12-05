package io.dlrwee.trackfit.workingset.exception;

import java.util.UUID;

public class WorkingSetNotFoundException extends RuntimeException {

    public WorkingSetNotFoundException() {
        super();
    }

    public WorkingSetNotFoundException(UUID id) {
        super(createMessage(id));
    }

    public WorkingSetNotFoundException(Throwable cause) {
        super(cause);
    }

    public WorkingSetNotFoundException(UUID id, Throwable cause) {
        super(createMessage(id), cause);
    }

    private static String createMessage(UUID id) {
        return "Working set with id '%s' was not found".formatted(id);
    }
}
