package com.martacotera.viajes.aplicacion;

import com.martacotera.viajes.dominio.PaymentMethod;
import java.util.List;
import java.util.UUID;

public record RegisterPaymentCommand(UUID tripId, List<UUID> reservationIds, PaymentMethod method, String user) {
}
