package com.martacotera.acceso.dominio;

/** Un dato del usuario o su clave nueva no es valido. */
public class InvalidUserException extends RuntimeException {

    public InvalidUserException(String message) {
        super(message);
    }
}
