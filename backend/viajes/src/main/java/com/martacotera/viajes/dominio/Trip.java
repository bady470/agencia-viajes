package com.martacotera.viajes.dominio;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Una salida del bus con sus puestos. Es la raiz: toda reserva y todo pago se cambia a traves del viaje. */
public final class Trip {

    public static final int MAX_SEATS_PER_CUSTOMER = 10;
    private static final ZoneId COLOMBIA = ZoneId.of("America/Bogota");

    private final UUID id;
    private TripDetails details;
    private final List<Reservation> reservations;

    public Trip(UUID id, TripDetails details, List<Reservation> reservations) {
        this.id = id;
        this.details = details;
        this.reservations = new ArrayList<>(reservations);
    }

    public static Trip schedule(TripDetails details) {
        return new Trip(UUID.randomUUID(), details, List.of());
    }

    public void changeDetails(TripDetails newDetails) {
        boolean seatLost = activeReservations().stream().anyMatch(r -> r.seat() > newDetails.seatCount());
        if (seatLost) {
            throw new TripConflictException("Hay puestos reservados por encima de esa cantidad. Libéralos primero.");
        }
        this.details = newDetails;
    }

    /** Reserva hecha por el equipo: no vence. O se reservan todos los puestos, o ninguno. */
    public Booking book(List<SeatRequest> seats) {
        return add(seats, null);
    }

    /** Reserva que hace un cliente por su cuenta: exige sus datos y se vence si no paga a tiempo. */
    public Booking bookAsCustomer(List<SeatRequest> seats, Duration hold, Instant now) {
        if (!isOpen(now)) {
            throw new TripConflictException("Este viaje ya salió.");
        }
        if (seats.size() > MAX_SEATS_PER_CUSTOMER) {
            throw new InvalidTripException("Puedes reservar hasta " + MAX_SEATS_PER_CUSTOMER
                + " puestos a la vez. Para grupos más grandes, escríbenos.");
        }
        seats.forEach(s -> s.passenger().requireComplete());
        return add(seats, now.plus(hold));
    }

    private Booking add(List<SeatRequest> seats, Instant expiresAt) {
        if (seats.isEmpty()) {
            throw new InvalidTripException("Escoge al menos un puesto.");
        }
        Set<Integer> taken = new HashSet<>();
        activeReservations().forEach(r -> taken.add(r.seat()));
        for (SeatRequest s : seats) {
            if (s.seat() < 1 || s.seat() > details.seatCount()) {
                throw new InvalidTripException("El puesto " + s.seat() + " no existe en este bus.");
            }
            if (!taken.add(s.seat())) {
                throw new TripConflictException("El puesto " + s.seat() + " ya está reservado. Escoge otro.");
            }
        }
        String code = BookingCode.next();
        List<Reservation> added = seats.stream().map(s -> new Reservation(UUID.randomUUID(), code, s.seat(),
            details.fare(), s.passenger(), expiresAt, null, List.of())).toList();
        reservations.addAll(added);
        return new Booking(code, this, added);
    }

    public Booking booking(String code) {
        List<Reservation> found = reservations.stream().filter(r -> r.bookingCode().equals(code)).toList();
        if (found.isEmpty()) {
            throw new TripNotFoundException("No encontramos una reserva con ese código.");
        }
        return new Booking(code, this, found);
    }

    public void changePassenger(UUID reservationId, Passenger passenger) {
        active(reservationId).changePassenger(passenger);
    }

    public void pay(Collection<UUID> ids, PaymentMethod method, String user, Instant now) {
        active(ids).forEach(r -> r.pay(method, user, now));
    }

    public void voidPayment(Collection<UUID> ids, String user, Instant now) {
        active(ids).forEach(r -> r.voidPayment(user, now));
    }

    /** Libera los puestos. Quedan guardados como cancelados, con su pago, por si hay que devolver plata. */
    public void release(Collection<UUID> ids, Instant now) {
        active(ids).forEach(r -> r.cancel(now));
    }

    /** Suelta los puestos de clientes que no pagaron a tiempo. */
    public Trip expireHolds(Instant now) {
        reservations.forEach(r -> r.expire(now));
        return this;
    }

    /** Solo se borra un viaje creado por error: con reservas, aunque esten canceladas, hay historia que conservar. */
    public void requireDeletable() {
        if (!reservations.isEmpty()) {
            throw new TripConflictException("Este viaje ya tuvo reservas y no se puede borrar.");
        }
    }

    /** Si todavia se puede reservar. Sin hora definida, hasta que termine el dia del viaje. */
    public boolean isOpen(Instant now) {
        LocalTime time = details.time() == null ? LocalTime.MAX : details.time();
        return LocalDateTime.ofInstant(now, COLOMBIA).isBefore(details.date().atTime(time));
    }

    private List<Reservation> active(Collection<UUID> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new InvalidTripException("Escoge al menos un puesto.");
        }
        return ids.stream().distinct().map(this::active).toList();
    }

    private Reservation active(UUID reservationId) {
        return activeReservations().stream().filter(r -> r.id().equals(reservationId)).findFirst()
            .orElseThrow(() -> new TripNotFoundException("Esa reserva no existe o ya fue liberada."));
    }

    public List<Reservation> activeReservations() {
        return reservations.stream().filter(Reservation::isActive).toList();
    }

    public long received() {
        return activeReservations().stream().filter(Reservation::isPaid).mapToLong(Reservation::fare).sum();
    }

    public long pending() {
        return activeReservations().stream().filter(r -> !r.isPaid()).mapToLong(Reservation::fare).sum();
    }

    /** Plata recibida de puestos que despues se liberaron. */
    public long receivedFromReleased() {
        return reservations.stream().filter(r -> !r.isActive() && r.isPaid()).mapToLong(Reservation::fare).sum();
    }

    public UUID id() {
        return id;
    }

    public TripDetails details() {
        return details;
    }

    public List<Reservation> reservations() {
        return List.copyOf(reservations);
    }
}
