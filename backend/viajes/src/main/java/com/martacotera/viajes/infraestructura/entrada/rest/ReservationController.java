package com.martacotera.viajes.infraestructura.entrada.rest;

import com.martacotera.viajes.aplicacion.BookSeatsCommand;
import com.martacotera.viajes.aplicacion.ChangePassengerCommand;
import com.martacotera.viajes.aplicacion.RegisterPaymentCommand;
import com.martacotera.viajes.aplicacion.ReleaseSeatsCommand;
import com.martacotera.viajes.aplicacion.VoidPaymentCommand;
import com.martacotera.viajes.puertos.entrada.ReservationPort;
import java.security.Principal;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Los puestos de un viaje, para el equipo. Las tres acciones sobre varios puestos reciben la lista de reservas. */
@RestController
@RequestMapping("/api/v1/trips/{tripId}")
class ReservationController {

    private final ReservationPort reservations;

    ReservationController(ReservationPort reservations) {
        this.reservations = reservations;
    }

    @PostMapping("/reservations")
    @ResponseStatus(HttpStatus.CREATED)
    TripResponse book(@PathVariable UUID tripId, @RequestBody SeatsRequest r) {
        return TripResponse.from(reservations.book(new BookSeatsCommand(tripId, r.toSeats())));
    }

    @PutMapping("/reservations/{id}/passenger")
    TripResponse changePassenger(@PathVariable UUID tripId, @PathVariable UUID id, @RequestBody PassengerRequest r) {
        return TripResponse.from(
            reservations.changePassenger(new ChangePassengerCommand(tripId, id, r.toPassenger())));
    }

    @PostMapping("/payments")
    TripResponse pay(@PathVariable UUID tripId, @RequestBody PaymentRequest r, Principal user) {
        return TripResponse.from(reservations.registerPayment(
            new RegisterPaymentCommand(tripId, r.reservationIds(), r.method(), user.getName())));
    }

    @PostMapping("/voided-payments")
    TripResponse voidPayment(@PathVariable UUID tripId, @RequestBody ReservationsRequest r, Principal user) {
        return TripResponse.from(
            reservations.voidPayment(new VoidPaymentCommand(tripId, r.reservationIds(), user.getName())));
    }

    @PostMapping("/released-seats")
    TripResponse release(@PathVariable UUID tripId, @RequestBody ReservationsRequest r) {
        return TripResponse.from(reservations.release(new ReleaseSeatsCommand(tripId, r.reservationIds())));
    }
}
