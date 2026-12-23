package com.martacotera.viajes.aplicacion;

import com.martacotera.viajes.dominio.SeatRequest;
import java.util.List;
import java.util.UUID;

public record BookSeatsCommand(UUID tripId, List<SeatRequest> seats) {
}
