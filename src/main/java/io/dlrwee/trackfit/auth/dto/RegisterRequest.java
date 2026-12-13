package io.dlrwee.trackfit.auth.dto;

import io.dlrwee.trackfit.user.entity.User;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(

        @NotBlank(message = "Введите имя пользователя.")
        @Size(
                min = User.USERNAME_MIN_LENGTH,
                max = User.USERNAME_MAX_LENGTH,
                message = "Имя пользователя должно содержать от 3 до 32 символов."
        )
        @Pattern(
                regexp = "[A-Za-z0-9_.-]+",
                message = "Имя пользователя может содержать только латинские буквы, цифры, точку, дефис и подчёркивание."
        )
        String username,

        @NotBlank(message = "Введите пароль.")
        @Size(
                min = User.PASSWORD_MIN_LENGTH,
                max = User.PASSWORD_MAX_LENGTH,
                message = "Пароль должен содержать от 8 до 128 символов."
        )
        String password
) {

    public RegisterRequest {
        if (username != null) {
            username = username.trim();
        }
    }
}
