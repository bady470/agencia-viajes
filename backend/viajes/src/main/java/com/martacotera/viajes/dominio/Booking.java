package com.martacotera.viajes.dominio;

import java.util.List;

/** Los puestos que se reservaron juntos, con un mismo codigo. */
public record Booking(String code, Trip trip, List<Reservation> reservations) {
}
