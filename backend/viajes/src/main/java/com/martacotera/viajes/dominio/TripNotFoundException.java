package com.martacotera.viajes.dominio;

/** El viaje, la reserva o el abono pedido no existe. */
public class TripNotFoundException extends TripException {

    public TripNotFoundException(String message) {
        super(message);
    }
}
