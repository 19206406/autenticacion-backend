package com.udea.tecnica.authentication_backend.repository;

import java.util.Optional;
import org.springframework.stereotype.Repository;

import com.udea.tecnica.authentication_backend.interfaces.IUserProfileRepository;
import com.udea.tecnica.authentication_backend.model.UserProfile;
import com.udea.tecnica.authentication_backend.repository.jpa.UserProfileJpaRepository;

@Repository
public class UserProfileRepository implements IUserProfileRepository {
    private final UserProfileJpaRepository jpaRepository;

    public UserProfileRepository(UserProfileJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<UserProfile> findByUserId(Long userId) {
        return jpaRepository.findByUserId(userId);
    }

    @Override
    public boolean existsByUserId(Long userId) {
        return jpaRepository.existsByUserId(userId);
    }

    @Override
    public boolean existsByDocumentNumber(String documentNumber) {
        return jpaRepository.existsByDocumentNumber(documentNumber);
    }

    @Override
    public boolean existsByDocumentNumberForAnotherUser(String documentNumber, Long userId) {
        return jpaRepository.existsByDocumentNumberAndUserIdNot(documentNumber, userId);
    }

    @Override
    public UserProfile save(UserProfile profile) {
        return jpaRepository.saveAndFlush(profile);
    }
}
