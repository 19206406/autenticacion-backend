package com.udea.tecnica.authentication_backend.interfaces;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.udea.tecnica.authentication_backend.model.User;

public interface IUserJpaRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}
