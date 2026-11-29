package com.udea.tecnica.authentication_backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.udea.tecnica.authentication_backend.dto.UserProfileRequest;
import com.udea.tecnica.authentication_backend.dto.UserProfileResponse;
import com.udea.tecnica.authentication_backend.interfaces.IUserProfileService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users/{userId}/profile")
@Tag(name = "Perfil de usuario", description = "Crear, actualizar y consultar el perfil de un usuario; requiere sesión activa")
public class UserProfileController {
    private final IUserProfileService service;

    public UserProfileController(IUserProfileService service) {
        this.service = service;
    }

    @Operation(summary = "Crear perfil", description = "404 si el usuario no existe; 409 si ya tiene perfil o el documento ya está registrado")
    @PostMapping
    public ResponseEntity<UserProfileResponse> create(@PathVariable Long userId,
            @Valid @RequestBody UserProfileRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(userId, request));
    }

    @Operation(summary = "Actualizar perfil", description = "Reemplaza todos los datos; 404 si el usuario o el perfil no existen; 409 si el documento ya está registrado")
    @PutMapping
    public UserProfileResponse update(@PathVariable Long userId,
            @Valid @RequestBody UserProfileRequest request) {
        return service.update(userId, request);
    }

    @Operation(summary = "Obtener perfil", description = "404 si el usuario o el perfil no existen")
    @GetMapping
    public UserProfileResponse findByUserId(@PathVariable Long userId) {
        return service.findByUserId(userId);
    }
}
