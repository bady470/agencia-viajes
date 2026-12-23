package com.martacotera.viajes.dominio;

/** Regla de negocio de los viajes que no se cumplio. El mensaje lo lee la persona que usa la aplicacion. */
public abstract class TripException extends RuntimeException {

    protected TripException(String message) {
        super(message);
    }
}
