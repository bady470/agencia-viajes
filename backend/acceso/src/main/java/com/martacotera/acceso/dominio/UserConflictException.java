package com.martacotera.acceso.dominio;

/** Ya hay un usuario con ese correo. */
public class UserConflictException extends RuntimeException {

    public UserConflictException(String message) {
        super(message);
    }
}
