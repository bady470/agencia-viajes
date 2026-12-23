package com.martacotera.viajes.dominio;

/** Un puesto pedido y quien lo va a ocupar. */
public record SeatRequest(int seat, Passenger passenger) {
}
