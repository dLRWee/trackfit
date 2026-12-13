package io.dlrwee.trackfit.auth.exception;

public class InvalidPasswordException extends RuntimeException {

    public InvalidPasswordException() {
        super("Текущий пароль указан неверно.");
    }
}
