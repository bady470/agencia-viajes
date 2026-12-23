package com.martacotera.viajes.infraestructura.entrada.rest;

import com.martacotera.viajes.dominio.PaymentMethod;
import com.martacotera.viajes.dominio.Trip;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * Un puesto ya pagado. Solo para el administrador.
 *
 * @param released el puesto se libero despues: puede que haya que devolver la plata
 */
record ReceivedPaymentResponse(UUID tripId, LocalDate date, String destination, int seat, String name, long amount,
                               PaymentMethod method, Instant paidAt, String receivedBy, boolean released) {

    static Stream<ReceivedPaymentResponse> from(Trip trip) {
        return trip.reservations().stream().flatMap(r -> r.payment().stream().map(p ->
            new ReceivedPaymentResponse(trip.id(), trip.details().date(), trip.details().destination(), r.seat(),
                r.passenger().name(), r.fare(), p.method(), p.paidAt(), p.receivedBy(), !r.isActive())));
    }
}
