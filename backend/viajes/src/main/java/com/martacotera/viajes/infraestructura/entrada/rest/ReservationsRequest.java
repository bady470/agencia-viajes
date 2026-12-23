package com.martacotera.viajes.infraestructura.entrada.rest;

import java.util.List;
import java.util.UUID;

record ReservationsRequest(List<UUID> reservationIds) {
}
