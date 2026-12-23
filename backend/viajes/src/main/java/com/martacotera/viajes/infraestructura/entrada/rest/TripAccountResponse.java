package com.martacotera.viajes.infraestructura.entrada.rest;

import com.martacotera.viajes.dominio.Trip;
import java.time.LocalDate;
import java.util.UUID;

/** Las cuentas de una salida. Solo para el administrador. */
record TripAccountResponse(UUID id, LocalDate date, String destination, int seatCount, int seatsSold, long received,
                           long pending, long receivedFromReleased) {

    static TripAccountResponse from(Trip trip) {
        return new TripAccountResponse(trip.id(), trip.details().date(), trip.details().destination(),
            trip.details().seatCount(), trip.activeReservations().size(), trip.received(), trip.pending(),
            trip.receivedFromReleased());
    }
}
