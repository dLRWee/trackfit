package io.dlrwee.trackfit.exercise.handler;

import io.dlrwee.trackfit.exercise.exception.ExerciseInUseException;
import io.dlrwee.trackfit.exercise.exception.ExerciseNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ExerciseExceptionHandler {

    @ExceptionHandler(exception = ExerciseNotFoundException.class)
    public ErrorResponse handleNotFound(ExerciseNotFoundException exception) {
        return ErrorResponse.create(
                exception,
                HttpStatusCode.valueOf(HttpStatus.NOT_FOUND.value()),
                exception.getMessage()
        );
    }

    @ExceptionHandler(exception = ExerciseInUseException.class)
    public ErrorResponse handleInUse(ExerciseInUseException exception) {
        return ErrorResponse.create(
                exception,
                HttpStatusCode.valueOf(HttpStatus.CONFLICT.value()),
                exception.getMessage()
        );
    }
}
