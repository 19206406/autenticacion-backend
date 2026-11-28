package com.udea.tecnica.authentication_backend.exception;

public class ProfileAlreadyExistsException extends RuntimeException {
    public ProfileAlreadyExistsException() {
        super("El usuario ya tiene un perfil");
    }
}
