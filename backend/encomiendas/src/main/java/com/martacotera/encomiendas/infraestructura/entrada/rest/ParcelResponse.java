package com.martacotera.encomiendas.infraestructura.entrada.rest;

import com.martacotera.encomiendas.dominio.Parcel;
import com.martacotera.encomiendas.dominio.ParcelDetails;
import com.martacotera.encomiendas.dominio.ParcelStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

record ParcelResponse(UUID id, String trackingCode, Instant registeredAt, String senderName, String senderPhone,
                      String recipientName, String recipientPhone, String destination, LocalDate departureDate,
                      String description, BigDecimal weightKg, long price, ParcelStatus status, boolean paid, Instant paidAt,
                      String paidTo, Instant deliveredAt) {

    static ParcelResponse from(Parcel p) {
        ParcelDetails d = p.details();
        return new ParcelResponse(p.id(), p.trackingCode(), p.registeredAt(), d.sender().name(), d.sender().phone(),
            d.recipient().name(), d.recipient().phone(), d.destination(), d.departureDate(), d.description(),
            d.weightKg(), d.price(), p.status(), p.isPaid(), p.paidAt(), p.paidTo(), p.deliveredAt());
    }
}
