package com.martacotera.viajes.aplicacion;

import java.util.List;
import java.util.UUID;

public record VoidPaymentCommand(UUID tripId, List<UUID> reservationIds, String user) {
}
