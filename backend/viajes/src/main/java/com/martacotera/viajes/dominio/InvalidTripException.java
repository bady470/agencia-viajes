package com.martacotera.viajes.dominio;

/** Un dato del viaje, del pasajero o del abono no es valido. */
public class InvalidTripException extends TripException {

    public InvalidTripException(String message) {
        super(message);
    }
}
