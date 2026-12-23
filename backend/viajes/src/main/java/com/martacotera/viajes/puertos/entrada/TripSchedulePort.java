package com.martacotera.viajes.puertos.entrada;

import com.martacotera.viajes.aplicacion.ChangeTripCommand;
import com.martacotera.viajes.dominio.Trip;
import com.martacotera.viajes.dominio.TripDetails;
import java.util.List;
import java.util.UUID;

/** Las salidas del bus: programarlas, corregirlas y consultarlas. */
public interface TripSchedulePort {

    List<Trip> list();

    Trip get(UUID tripId);

    Trip schedule(TripDetails details);

    Trip change(ChangeTripCommand command);

    void delete(UUID tripId);
}
