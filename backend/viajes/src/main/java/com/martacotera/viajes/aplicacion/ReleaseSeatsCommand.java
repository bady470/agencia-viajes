package com.martacotera.viajes.aplicacion;

import java.util.List;
import java.util.UUID;

public record ReleaseSeatsCommand(UUID tripId, List<UUID> reservationIds) {
}
