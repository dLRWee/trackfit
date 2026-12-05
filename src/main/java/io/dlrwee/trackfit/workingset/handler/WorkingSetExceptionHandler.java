package io.dlrwee.trackfit.workingset.handler;

import io.dlrwee.trackfit.workingset.exception.WorkingSetNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class WorkingSetExceptionHandler {

    @ExceptionHandler(exception = WorkingSetNotFoundException.class)
    public ErrorResponse handleNotFound(WorkingSetNotFoundException exception) {
        return ErrorResponse.create(
                exception,
                HttpStatusCode.valueOf(HttpStatus.NOT_FOUND.value()),
                exception.getMessage()
        );
    }
}
