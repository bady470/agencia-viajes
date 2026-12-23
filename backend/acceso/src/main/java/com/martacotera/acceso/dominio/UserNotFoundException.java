package com.martacotera.acceso.dominio;

/** El usuario pedido no existe o no se puede administrar. */
public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException(String message) {
        super(message);
    }
}
