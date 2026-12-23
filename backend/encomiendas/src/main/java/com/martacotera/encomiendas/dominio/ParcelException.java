package com.martacotera.encomiendas.dominio;

/** Regla de negocio de las encomiendas que no se cumplio. El mensaje lo lee la persona que usa la aplicacion. */
public abstract class ParcelException extends RuntimeException {

    protected ParcelException(String message) {
        super(message);
    }
}
