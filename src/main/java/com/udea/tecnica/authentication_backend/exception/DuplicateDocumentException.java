package com.udea.tecnica.authentication_backend.exception;

public class DuplicateDocumentException extends RuntimeException {
    public DuplicateDocumentException() {
        super("El número de documento ya está registrado");
    }
}
