package com.martacotera.viajes.aplicacion;

import com.martacotera.viajes.dominio.TripDetails;
import java.util.UUID;

public record ChangeTripCommand(UUID tripId, TripDetails details) {
}
