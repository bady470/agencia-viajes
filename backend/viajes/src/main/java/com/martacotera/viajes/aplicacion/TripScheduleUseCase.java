package com.martacotera.viajes.aplicacion;

import com.martacotera.viajes.dominio.Trip;
import com.martacotera.viajes.dominio.TripDetails;
import com.martacotera.viajes.dominio.TripNotFoundException;
import com.martacotera.viajes.puertos.entrada.TripSchedulePort;
import com.martacotera.viajes.puertos.salida.TripRepositoryPort;
import java.time.Clock;
import java.util.List;
import java.util.UUID;
import org.springframework.transaction.annotation.Transactional;

@Transactional
public class TripScheduleUseCase implements TripSchedulePort {

    private final TripRepositoryPort trips;
    private final Clock clock;

    public TripScheduleUseCase(TripRepositoryPort trips, Clock clock) {
        this.trips = trips;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Trip> list() {
        return trips.findAll().stream().map(t -> t.expireHolds(clock.instant())).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Trip get(UUID tripId) {
        return trips.findById(tripId).orElseThrow(TripScheduleUseCase::notFound).expireHolds(clock.instant());
    }

    @Override
    public Trip schedule(TripDetails details) {
        Trip trip = Trip.schedule(details);
        trips.save(trip);
        return trip;
    }

    @Override
    public Trip change(ChangeTripCommand command) {
        Trip trip = trips.findByIdForUpdate(command.tripId()).orElseThrow(TripScheduleUseCase::notFound)
            .expireHolds(clock.instant());
        trip.changeDetails(command.details());
        trips.save(trip);
        return trip;
    }

    @Override
    public void delete(UUID tripId) {
        Trip trip = trips.findByIdForUpdate(tripId).orElseThrow(TripScheduleUseCase::notFound);
        trip.requireDeletable();
        trips.delete(tripId);
    }

    static TripNotFoundException notFound() {
        return new TripNotFoundException("Ese viaje no existe o ya no está disponible.");
    }
}
