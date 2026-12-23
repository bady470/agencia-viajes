package com.martacotera.viajes.dominio;

/** La operacion choca con el estado actual del viaje (puesto ocupado, viaje con reservas). */
public class TripConflictException extends TripException {

    public TripConflictException(String message) {
        super(message);
    }
}
