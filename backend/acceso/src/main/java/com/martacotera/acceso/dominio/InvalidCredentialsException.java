package com.martacotera.acceso.dominio;

/** No dice si fallo el usuario, la clave o si esta bloqueado, para no dar pistas. */
public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("Usuario o contraseña incorrectos. Tras 5 intentos fallidos hay que esperar 15 minutos.");
    }
}
