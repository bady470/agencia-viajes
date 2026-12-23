package com.martacotera.viajes.infraestructura.entrada.rest;

import com.martacotera.viajes.dominio.Payment;
import com.martacotera.viajes.dominio.PaymentMethod;
import com.martacotera.viajes.dominio.Reservation;
import com.martacotera.viajes.dominio.Trip;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/** Un viaje con sus reservas vigentes, por numero de puesto. */
record TripResponse(TripSummaryResponse trip, List<ReservationItem> reservations) {

    record ReservationItem(UUID id, String bookingCode, int seat, String name, String document, String phone,
                           String boardingPoint, long fare, Instant expiresAt, PaymentItem payment) {

        static ReservationItem from(Reservation r) {
            return new ReservationItem(r.id(), r.bookingCode(), r.seat(), r.passenger().name(),
                r.passenger().document(), r.passenger().phone(), r.passenger().boardingPoint(), r.fare(),
                r.expiresAt(), r.payment().map(PaymentItem::from).orElse(null));
        }
    }

    record PaymentItem(PaymentMethod method, Instant paidAt, String receivedBy) {

        static PaymentItem from(Payment p) {
            return new PaymentItem(p.method(), p.paidAt(), p.receivedBy());
        }
    }

    static TripResponse from(Trip trip) {
        return new TripResponse(TripSummaryResponse.from(trip), trip.activeReservations().stream()
            .sorted(Comparator.comparingInt(Reservation::seat)).map(ReservationItem::from).toList());
    }
}
