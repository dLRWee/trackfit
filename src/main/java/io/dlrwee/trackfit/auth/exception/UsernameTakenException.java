package io.dlrwee.trackfit.auth.exception;

public class UsernameTakenException extends RuntimeException {

    public UsernameTakenException(String username) {
        super("Имя пользователя «" + username + "» уже занято.");
    }
}
