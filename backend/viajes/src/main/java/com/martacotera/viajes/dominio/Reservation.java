package com.martacotera.viajes.dominio;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Un puesto apartado: por pagar o pagado, sin pagos parciales. Guarda el precio del momento de la reserva: si despues
 * cambia el del viaje, a quien ya reservo se le respeta el suyo.
 */
public final class Reservation {

    private final UUID id;
    private final String bookingCode;
    private final int seat;
    private final long fare;
    private Passenger passenger;
    /** Hasta cuando se guarda sin pagar. Nulo si no vence: la hizo alguien del equipo o ya se pago. */
    private Instant expiresAt;
    private Instant cancelledAt;
    private final List<Payment> payments;

    public Reservation(UUID id, String bookingCode, int seat, long fare, Passenger passenger, Instant expiresAt,
                       Instant cancelledAt, List<Payment> payments) {
        this.id = id;
        this.bookingCode = bookingCode;
        this.seat = seat;
        this.fare = fare;
        this.passenger = passenger;
        this.expiresAt = expiresAt;
        this.cancelledAt = cancelledAt;
        this.payments = new ArrayList<>(payments);
    }

    void changePassenger(Passenger newPassenger) {
        this.passenger = newPassenger;
    }

    void pay(PaymentMethod method, String user, Instant now) {
        if (isPaid()) {
            throw new TripConflictException("El puesto " + seat + " ya está pagado.");
        }
        payments.add(new Payment(UUID.randomUUID(), method, now, user, null, null));
        expiresAt = null;
    }

    void voidPayment(String user, Instant now) {
        if (!isPaid()) {
            throw new TripConflictException("El puesto " + seat + " no está pagado.");
        }
        payments.replaceAll(p -> p.isVoided() ? p : p.voided(user, now));
    }

    void cancel(Instant now) {
        this.cancelledAt = now;
    }

    void expire(Instant now) {
        if (isActive() && expiresAt != null && !now.isBefore(expiresAt)) {
            cancel(expiresAt);
        }
    }

    public boolean isActive() {
        return cancelledAt == null;
    }

    public Optional<Payment> payment() {
        return payments.stream().filter(p -> !p.isVoided()).findFirst();
    }

    public boolean isPaid() {
        return payment().isPresent();
    }

    public UUID id() {
        return id;
    }

    public String bookingCode() {
        return bookingCode;
    }

    public int seat() {
        return seat;
    }

    public long fare() {
        return fare;
    }

    public Passenger passenger() {
        return passenger;
    }

    public Instant expiresAt() {
        return expiresAt;
    }

    public Instant cancelledAt() {
        return cancelledAt;
    }

    public List<Payment> payments() {
        return List.copyOf(payments);
    }
}
