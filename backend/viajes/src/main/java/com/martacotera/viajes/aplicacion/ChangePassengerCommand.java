package com.martacotera.viajes.aplicacion;

import com.martacotera.viajes.dominio.Passenger;
import java.util.UUID;

public record ChangePassengerCommand(UUID tripId, UUID reservationId, Passenger passenger) {
}
