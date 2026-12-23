package com.martacotera.viajes.infraestructura.entrada.rest;

import com.martacotera.viajes.dominio.Reservation;
import com.martacotera.viajes.dominio.Trip;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Una reserva con puestos por cobrar. Solo cuenta los que faltan por pagar. */
record PendingBookingResponse(String code, UUID tripId, LocalDate date, String destination, String name, String phone,
                              List<Integer> seats, List<UUID> reservationIds, long total, Instant expiresAt) {

    static Stream<PendingBookingResponse> from(Trip trip) {
        return trip.activeReservations().stream().filter(r -> !r.isPaid())
            .sorted(Comparator.comparingInt(Reservation::seat))
            .collect(Collectors.groupingBy(Reservation::bookingCode, LinkedHashMap::new, Collectors.toList()))
            .values().stream().map(group -> of(trip, group));
    }

    private static PendingBookingResponse of(Trip trip, List<Reservation> group) {
        Reservation first = group.getFirst();
        return new PendingBookingResponse(first.bookingCode(), trip.id(), trip.details().date(),
            trip.details().destination(), first.passenger().name(), first.passenger().phone(),
            group.stream().map(Reservation::seat).toList(), group.stream().map(Reservation::id).toList(),
            group.stream().mapToLong(Reservation::fare).sum(), first.expiresAt());
    }
}
