package com.martacotera.viajes.aplicacion;

import com.martacotera.viajes.dominio.BoardingPoint;
import com.martacotera.viajes.dominio.Booking;
import com.martacotera.viajes.dominio.InvalidTripException;
import com.martacotera.viajes.dominio.Trip;
import com.martacotera.viajes.dominio.TripNotFoundException;
import com.martacotera.viajes.puertos.entrada.CustomerBookingPort;
import com.martacotera.viajes.puertos.salida.BoardingPointRepositoryPort;
import com.martacotera.viajes.puertos.salida.BookingMailPort;
import com.martacotera.viajes.puertos.salida.TripRepositoryPort;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.transaction.annotation.Transactional;

@Transactional
public class CustomerBookingUseCase implements CustomerBookingPort {

    private final TripRepositoryPort trips;
    private final BoardingPointRepositoryPort points;
    private final BookingMailPort mail;
    private final Duration hold;
    private final Clock clock;

    public CustomerBookingUseCase(TripRepositoryPort trips, BoardingPointRepositoryPort points, BookingMailPort mail,
                                  Duration hold, Clock clock) {
        this.trips = trips;
        this.points = points;
        this.mail = mail;
        this.hold = hold;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Trip> openTrips() {
        Instant now = clock.instant();
        return trips.findAll().stream().filter(t -> t.isOpen(now)).map(t -> t.expireHolds(now)).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Trip openTrip(UUID tripId) {
        Instant now = clock.instant();
        return trips.findById(tripId).filter(t -> t.isOpen(now)).orElseThrow(TripScheduleUseCase::notFound)
            .expireHolds(now);
    }

    @Override
    public Booking book(BookAsCustomerCommand command) {
        requireKnownBoardingPoint(command);
        Instant now = clock.instant();
        Trip trip = trips.findByIdForUpdate(command.tripId()).orElseThrow(TripScheduleUseCase::notFound)
            .expireHolds(now);
        Booking booking = trip.bookAsCustomer(command.seats(), hold, now);
        trips.save(trip);
        if (command.email() != null && mail.isEnabled()) {
            mail.sendBooking(booking, command.email());
        }
        return booking;
    }

    @Override
    public boolean sendsEmail() {
        return mail.isEnabled();
    }

    /** Mientras no se haya creado ningun punto, no se le puede exigir uno al cliente. */
    private void requireKnownBoardingPoint(BookAsCustomerCommand command) {
        List<String> names = points.findAll().stream().map(BoardingPoint::name).toList();
        boolean known = command.seats().stream().map(s -> s.passenger().boardingPoint())
            .allMatch(p -> names.isEmpty() ? p.isEmpty() : names.contains(p));
        if (!known) {
            throw new InvalidTripException("Escoge un punto de recogida de la lista.");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Booking find(String bookingCode) {
        String code = bookingCode.strip().toUpperCase(java.util.Locale.ROOT);
        return trips.findIdByBookingCode(code).flatMap(trips::findById)
            .orElseThrow(() -> new TripNotFoundException("No encontramos una reserva con ese código."))
            .expireHolds(clock.instant()).booking(code);
    }
}
