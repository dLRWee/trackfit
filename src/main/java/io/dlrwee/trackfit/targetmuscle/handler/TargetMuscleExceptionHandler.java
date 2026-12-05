package io.dlrwee.trackfit.targetmuscle.handler;

import io.dlrwee.trackfit.targetmuscle.exception.TargetMuscleInUseException;
import io.dlrwee.trackfit.targetmuscle.exception.TargetMuscleNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class TargetMuscleExceptionHandler {

    @ExceptionHandler(exception = TargetMuscleNotFoundException.class)
    public ErrorResponse handleNotFound(TargetMuscleNotFoundException exception) {
        return ErrorResponse.create(
                exception,
                HttpStatusCode.valueOf(HttpStatus.NOT_FOUND.value()),
                exception.getMessage()
        );
    }

    @ExceptionHandler(exception = TargetMuscleInUseException.class)
    public ErrorResponse handleInUse(TargetMuscleInUseException exception) {
        return ErrorResponse.create(
                exception,
                HttpStatusCode.valueOf(HttpStatus.CONFLICT.value()),
                exception.getMessage()
        );
    }
}
