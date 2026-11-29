package com.udea.tecnica.authentication_backend.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.udea.tecnica.authentication_backend.dto.UserProfileRequest;
import com.udea.tecnica.authentication_backend.dto.UserProfileResponse;
import com.udea.tecnica.authentication_backend.exception.DuplicateDocumentException;
import com.udea.tecnica.authentication_backend.exception.ProfileAlreadyExistsException;
import com.udea.tecnica.authentication_backend.exception.ProfileNotFoundException;
import com.udea.tecnica.authentication_backend.exception.UserNotFoundException;
import com.udea.tecnica.authentication_backend.interfaces.IUserProfileRepository;
import com.udea.tecnica.authentication_backend.interfaces.IUserProfileService;
import com.udea.tecnica.authentication_backend.interfaces.IUserRepository;
import com.udea.tecnica.authentication_backend.model.User;
import com.udea.tecnica.authentication_backend.model.UserProfile;

@Service
public class UserProfileService implements IUserProfileService {
    private final IUserProfileRepository profileRepository;
    private final IUserRepository userRepository;

    public UserProfileService(IUserProfileRepository profileRepository, IUserRepository userRepository) {
        this.profileRepository = profileRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public UserProfileResponse create(Long userId, UserProfileRequest request) {
        User user = findUser(userId);
        if (profileRepository.existsByUserId(userId)) {
            throw new ProfileAlreadyExistsException();
        }
        String documentNumber = request.documentNumber().trim();
        if (profileRepository.existsByDocumentNumber(documentNumber)) {
            throw new DuplicateDocumentException();
        }
        UserProfile profile = new UserProfile(user, request.documentType(), documentNumber,
                request.address().trim(), request.city().trim(), request.phone(), request.birthDate());
        return UserProfileResponse.from(profileRepository.save(profile));
    }

    @Override
    @Transactional
    public UserProfileResponse update(Long userId, UserProfileRequest request) {
        UserProfile profile = findProfile(userId);
        String documentNumber = request.documentNumber().trim();
        if (profileRepository.existsByDocumentNumberForAnotherUser(documentNumber, userId)) {
            throw new DuplicateDocumentException();
        }
        profile.update(request.documentType(), documentNumber,
                request.address().trim(), request.city().trim(), request.phone(), request.birthDate());
        return UserProfileResponse.from(profileRepository.save(profile));
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse findByUserId(Long userId) {
        return UserProfileResponse.from(findProfile(userId));
    }

    private User findUser(Long userId) {
        return userRepository.findById(userId).orElseThrow(UserNotFoundException::new);
    }

    private UserProfile findProfile(Long userId) {
        findUser(userId);
        return profileRepository.findByUserId(userId).orElseThrow(ProfileNotFoundException::new);
    }
}
