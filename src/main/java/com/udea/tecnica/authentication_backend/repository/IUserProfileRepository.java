package com.udea.tecnica.authentication_backend.repository;

import java.util.Optional;
import com.udea.tecnica.authentication_backend.model.UserProfile;

public interface IUserProfileRepository {

    Optional<UserProfile> findByUserId(Long userId);

    boolean existsByUserId(Long userId);

    boolean existsByDocumentNumber(String documentNumber);

    boolean existsByDocumentNumberForAnotherUser(String documentNumber, Long userId);

    UserProfile save(UserProfile profile);
}
