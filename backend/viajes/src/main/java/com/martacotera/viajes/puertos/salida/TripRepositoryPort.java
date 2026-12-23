package com.martacotera.viajes.puertos.salida;

import com.martacotera.viajes.dominio.Trip;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TripRepositoryPort {

    List<Trip> findAll();

    Optional<Trip> findById(UUID id);

    /** Igual que {@link #findById}, pero deja el viaje apartado hasta que termine la transaccion. */
    Optional<Trip> findByIdForUpdate(UUID id);

    /** El viaje al que pertenece un codigo de reserva. */
    Optional<UUID> findIdByBookingCode(String code);

    void save(Trip trip);

    void delete(UUID id);
}
