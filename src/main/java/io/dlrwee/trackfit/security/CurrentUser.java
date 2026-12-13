package io.dlrwee.trackfit.security;

import io.dlrwee.trackfit.user.entity.User;
import io.dlrwee.trackfit.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CurrentUser {

    private final UserRepository userRepository;

    public UUID id() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal principal) {
            return principal.id();
        }

        throw new IllegalStateException("Пользователь не аутентифицирован.");
    }

    public User entity() {
        return userRepository.getReferenceById(id());
    }
}
