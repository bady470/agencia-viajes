package com.martacotera.viajes.infraestructura.entrada.rest;

import com.martacotera.viajes.aplicacion.BookAsCustomerCommand;
import com.martacotera.viajes.dominio.BoardingPoint;
import com.martacotera.viajes.dominio.Booking;
import com.martacotera.viajes.dominio.ContactEmail;
import com.martacotera.viajes.dominio.Reservation;
import com.martacotera.viajes.dominio.Trip;
import com.martacotera.viajes.dominio.TripDetails;
import com.martacotera.viajes.puertos.entrada.BoardingPointPort;
import com.martacotera.viajes.puertos.entrada.CustomerBookingPort;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Lo que ve un cliente sin cuenta. Nunca devuelve datos personales de nadie, ni siquiera los que el escribio. */
@RestController
@RequestMapping("/api/v1/public")
class CustomerBookingController {

    /** @param email opcional; solo se usa para mandarle la reserva */
    record CustomerBookingRequest(List<SeatsRequest.SeatItem> seats, String email) {
    }

    /** @param email si se puede ofrecer el envio por correo */
    record BookingOptionsResponse(boolean email) {
    }

    enum BookingStatus {
        PENDING,
        PAID,
        CANCELLED
    }

    record OpenTripResponse(UUID id, LocalDate date, LocalTime time, String origin, String destination, long fare,
                            int seatCount, List<Integer> takenSeats) {

        static OpenTripResponse from(Trip trip) {
            TripDetails d = trip.details();
            return new OpenTripResponse(trip.id(), d.date(), d.time(), d.origin(), d.destination(), d.fare(),
                d.seatCount(), trip.activeReservations().stream().map(Reservation::seat).sorted().toList());
        }
    }

    record BookingResponse(String code, BookingStatus status, List<Integer> seats, long total, Instant expiresAt,
                           String boardingPoint, LocalDate date, LocalTime time, String origin, String destination) {

        /** Si el equipo libero parte de los puestos, solo cuentan los que siguen vigentes. */
        static BookingResponse from(Booking booking) {
            List<Reservation> active = booking.reservations().stream().filter(Reservation::isActive).toList();
            List<Reservation> shown = active.isEmpty() ? booking.reservations() : active;
            BookingStatus status = active.isEmpty() ? BookingStatus.CANCELLED
                : active.stream().allMatch(Reservation::isPaid) ? BookingStatus.PAID : BookingStatus.PENDING;
            long total = shown.stream().filter(r -> status != BookingStatus.PENDING || !r.isPaid())
                .mapToLong(Reservation::fare).sum();
            TripDetails d = booking.trip().details();
            return new BookingResponse(booking.code(), status, shown.stream().map(Reservation::seat).sorted().toList(),
                total, shown.getFirst().expiresAt(), shown.getFirst().passenger().boardingPoint(), d.date(), d.time(),
                d.origin(), d.destination());
        }
    }

    private final CustomerBookingPort bookings;
    private final BoardingPointPort points;

    CustomerBookingController(CustomerBookingPort bookings, BoardingPointPort points) {
        this.bookings = bookings;
        this.points = points;
    }

    @GetMapping("/trips")
    List<OpenTripResponse> trips() {
        return bookings.openTrips().stream().map(OpenTripResponse::from).toList();
    }

    @GetMapping("/trips/{id}")
    OpenTripResponse trip(@PathVariable UUID id) {
        return OpenTripResponse.from(bookings.openTrip(id));
    }

    @GetMapping("/boarding-points")
    List<BoardingPoint> boardingPoints() {
        return points.list();
    }

    @GetMapping("/booking-options")
    BookingOptionsResponse options() {
        return new BookingOptionsResponse(bookings.sendsEmail());
    }

    @PostMapping("/trips/{id}/bookings")
    @ResponseStatus(HttpStatus.CREATED)
    BookingResponse book(@PathVariable UUID id, @RequestBody CustomerBookingRequest r) {
        return BookingResponse.from(bookings.book(new BookAsCustomerCommand(id, new SeatsRequest(r.seats()).toSeats(), ContactEmail.ofNullable(r.email()))));
    }

    @GetMapping("/bookings/{code}")
    BookingResponse booking(@PathVariable String code) {
        return BookingResponse.from(bookings.find(code));
    }
}
