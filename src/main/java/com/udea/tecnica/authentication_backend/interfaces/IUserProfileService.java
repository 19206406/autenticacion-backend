package com.udea.tecnica.authentication_backend.interfaces;

import com.udea.tecnica.authentication_backend.dto.UserProfileRequest;
import com.udea.tecnica.authentication_backend.dto.UserProfileResponse;

public interface IUserProfileService {
    UserProfileResponse create(Long userId, UserProfileRequest request);

    UserProfileResponse update(Long userId, UserProfileRequest request);

    UserProfileResponse findByUserId(Long userId);
}
