package com.martacotera.viajes.infraestructura.entrada.rest;

import com.martacotera.viajes.dominio.PaymentMethod;
import java.util.List;
import java.util.UUID;

record PaymentRequest(List<UUID> reservationIds, PaymentMethod method) {
}
