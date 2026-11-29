package com.udea.tecnica.authentication_backend.security;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.udea.tecnica.authentication_backend.interfaces.IUserRepository;
import com.udea.tecnica.authentication_backend.util.EmailNormalizer;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final IUserRepository repository;

    public CustomUserDetailsService(IUserRepository repository) {
        this.repository = repository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        String normalized = EmailNormalizer.normalize(email);
        return repository.findByEmail(normalized)
                .map(user -> User.withUsername(user.getEmail())
                        .password(user.getPasswordHash())
                        .roles("USER")
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
    }
}
