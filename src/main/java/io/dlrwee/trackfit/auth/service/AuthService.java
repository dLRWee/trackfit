package io.dlrwee.trackfit.auth.service;

import io.dlrwee.trackfit.auth.dto.RegisterRequest;
import io.dlrwee.trackfit.auth.dto.UpdateAccountRequest;
import io.dlrwee.trackfit.auth.dto.UserResponse;

public interface AuthService {

    UserResponse register(RegisterRequest request);
    UserResponse currentUser();
    UserResponse updateAccount(UpdateAccountRequest request);
}
