package com.martacotera.viajes.infraestructura.entrada.rest;

import com.martacotera.viajes.dominio.Reservation;
import com.martacotera.viajes.dominio.Trip;
import com.martacotera.viajes.dominio.TripDetails;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

/** Una salida en la lista del equipo. Las sumas de plata van aparte, en {@link TripAccountResponse}. */
record TripSummaryResponse(UUID id, LocalDate date, LocalTime time, String origin, String destination, int seatCount,
                           long fare, int seatsSold, int seatsPaid) {

    static TripSummaryResponse from(Trip trip) {
        TripDetails d = trip.details();
        return new TripSummaryResponse(trip.id(), d.date(), d.time(), d.origin(), d.destination(), d.seatCount(),
            d.fare(), trip.activeReservations().size(),
            (int) trip.activeReservations().stream().filter(Reservation::isPaid).count());
    }
}
