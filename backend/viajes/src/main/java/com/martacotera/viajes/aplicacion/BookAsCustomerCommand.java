package com.martacotera.viajes.aplicacion;

import com.martacotera.viajes.dominio.ContactEmail;
import com.martacotera.viajes.dominio.SeatRequest;
import java.util.List;
import java.util.UUID;

/** @param email nulo si el cliente no quiere recibir la reserva por correo */
public record BookAsCustomerCommand(UUID tripId, List<SeatRequest> seats, ContactEmail email) {
}
