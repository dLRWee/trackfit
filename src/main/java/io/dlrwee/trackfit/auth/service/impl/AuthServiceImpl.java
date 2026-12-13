package io.dlrwee.trackfit.auth.service.impl;

import io.dlrwee.trackfit.auth.dto.RegisterRequest;
import io.dlrwee.trackfit.auth.dto.UpdateAccountRequest;
import io.dlrwee.trackfit.auth.dto.UserResponse;
import io.dlrwee.trackfit.auth.exception.InvalidPasswordException;
import io.dlrwee.trackfit.auth.exception.UsernameTakenException;
import io.dlrwee.trackfit.auth.service.AuthService;
import io.dlrwee.trackfit.security.CurrentUser;
import io.dlrwee.trackfit.user.entity.User;
import io.dlrwee.trackfit.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.rememberme.PersistentTokenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUser currentUser;
    private final PersistentTokenRepository persistentTokenRepository;

    @Override
    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByUsernameIgnoreCase(request.username())) {
            throw new UsernameTakenException(request.username());
        }

        User user = User.builder()
                .username(request.username())
                .password(passwordEncoder.encode(request.password()))
                .build();

        return toDto(userRepository.saveAndFlush(user));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse currentUser() {
        return toDto(getCurrentUser());
    }

    @Override
    @Transactional
    public UserResponse updateAccount(UpdateAccountRequest request) {
        User user = getCurrentUser();

        if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
            throw new InvalidPasswordException();
        }

        String previousUsername = user.getUsername();
        boolean credentialsChanged = false;

        if (request.newUsername() != null && !request.newUsername().equals(previousUsername)) {
            if (userRepository.existsByUsernameIgnoreCaseAndIdNot(request.newUsername(), user.getId())) {
                throw new UsernameTakenException(request.newUsername());
            }

            user.setUsername(request.newUsername());
            credentialsChanged = true;
        }

        if (request.newPassword() != null) {
            user.setPassword(passwordEncoder.encode(request.newPassword()));
            credentialsChanged = true;
        }

        if (credentialsChanged) {
            // Old remember-me cookies must no longer authenticate the account.
            persistentTokenRepository.removeUserTokens(previousUsername);
        }

        return toDto(userRepository.saveAndFlush(user));
    }

    private User getCurrentUser() {
        UUID id = currentUser.id();

        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalStateException("Аккаунт не найден."));
    }

    private UserResponse toDto(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .created(user.getCreated())
                .build();
    }
}
