package com.martacotera.encomiendas.infraestructura.entrada.rest;

import com.martacotera.encomiendas.dominio.Contact;
import com.martacotera.encomiendas.dominio.ParcelDetails;
import java.math.BigDecimal;
import java.time.LocalDate;

/** {@code paid} solo cuenta al registrar; despues el pago se cambia por su propia ruta. */
record ParcelRequest(String senderName, String senderPhone, String recipientName, String recipientPhone,
                     String destination, LocalDate departureDate, String description, BigDecimal weightKg, long price,
                     Boolean paid) {

    ParcelDetails toDetails() {
        return new ParcelDetails(new Contact(senderName, senderPhone), new Contact(recipientName, recipientPhone),
            destination, departureDate, description, weightKg, price);
    }
}
