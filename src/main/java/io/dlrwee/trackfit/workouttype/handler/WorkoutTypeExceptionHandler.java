package io.dlrwee.trackfit.workouttype.handler;

import io.dlrwee.trackfit.workouttype.exception.WorkoutTypeInUseException;
import io.dlrwee.trackfit.workouttype.exception.WorkoutTypeNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class WorkoutTypeExceptionHandler {

    @ExceptionHandler(exception = WorkoutTypeNotFoundException.class)
    public ErrorResponse handleNotFound(WorkoutTypeNotFoundException exception) {
        return ErrorResponse.create(
                exception,
                HttpStatusCode.valueOf(HttpStatus.NOT_FOUND.value()),
                exception.getMessage()
        );
    }

    @ExceptionHandler(exception = WorkoutTypeInUseException.class)
    public ErrorResponse handleInUse(WorkoutTypeInUseException exception) {
        return ErrorResponse.create(
                exception,
                HttpStatusCode.valueOf(HttpStatus.CONFLICT.value()),
                exception.getMessage()
        );
    }
}
