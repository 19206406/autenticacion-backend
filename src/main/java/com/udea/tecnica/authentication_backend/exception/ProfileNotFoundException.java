package com.udea.tecnica.authentication_backend.exception;

public class ProfileNotFoundException extends RuntimeException {
    public ProfileNotFoundException() {
        super("Perfil no encontrado");
    }
}
