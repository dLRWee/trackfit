package io.dlrwee.trackfit.workout.handler;

import io.dlrwee.trackfit.workout.exception.WorkoutNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class WorkoutExceptionHandler {

    @ExceptionHandler(exception = WorkoutNotFoundException.class)
    public ErrorResponse handleNotFound(WorkoutNotFoundException exception) {
        return ErrorResponse.create(
                exception,
                HttpStatusCode.valueOf(HttpStatus.NOT_FOUND.value()),
                exception.getMessage()
        );
    }
}
