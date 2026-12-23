package com.martacotera.viajes.aplicacion;

import com.martacotera.viajes.dominio.Trip;
import com.martacotera.viajes.puertos.entrada.ReservationPort;
import com.martacotera.viajes.puertos.salida.TripRepositoryPort;
import java.time.Clock;
import java.util.UUID;
import java.util.function.Consumer;
import org.springframework.transaction.annotation.Transactional;

/** Cada cambio aparta el viaje primero, para que dos personas no vendan el mismo puesto ni cobren dos veces. */
@Transactional
public class ReservationUseCase implements ReservationPort {

    private final TripRepositoryPort trips;
    private final Clock clock;

    public ReservationUseCase(TripRepositoryPort trips, Clock clock) {
        this.trips = trips;
        this.clock = clock;
    }

    @Override
    public Trip book(BookSeatsCommand c) {
        return change(c.tripId(), trip -> trip.book(c.seats()));
    }

    @Override
    public Trip changePassenger(ChangePassengerCommand c) {
        return change(c.tripId(), trip -> trip.changePassenger(c.reservationId(), c.passenger()));
    }

    @Override
    public Trip registerPayment(RegisterPaymentCommand c) {
        return change(c.tripId(), trip -> trip.pay(c.reservationIds(), c.method(), c.user(), clock.instant()));
    }

    @Override
    public Trip voidPayment(VoidPaymentCommand c) {
        return change(c.tripId(), trip -> trip.voidPayment(c.reservationIds(), c.user(), clock.instant()));
    }

    @Override
    public Trip release(ReleaseSeatsCommand c) {
        return change(c.tripId(), trip -> trip.release(c.reservationIds(), clock.instant()));
    }

    private Trip change(UUID tripId, Consumer<Trip> operation) {
        Trip trip = trips.findByIdForUpdate(tripId).orElseThrow(TripScheduleUseCase::notFound)
            .expireHolds(clock.instant());
        operation.accept(trip);
        trips.save(trip);
        return trip;
    }
}
