package com.udea.tecnica.authentication_backend.repository.jpa;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.udea.tecnica.authentication_backend.model.UserProfile;

public interface UserProfileJpaRepository extends JpaRepository<UserProfile, Long> {

    Optional<UserProfile> findByUserId(Long userId);

    boolean existsByUserId(Long userId);

    boolean existsByDocumentNumber(String documentNumber);

    boolean existsByDocumentNumberAndUserIdNot(String documentNumber, Long userId);
}
