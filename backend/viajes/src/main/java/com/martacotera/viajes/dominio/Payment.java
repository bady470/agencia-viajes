package com.martacotera.viajes.dominio;

import java.time.Instant;
import java.util.UUID;

/**
 * El pago completo de un puesto y quien lo recibio. No se borra: si se marco por error, se anula y queda el registro.
 */
public record Payment(UUID id, PaymentMethod method, Instant paidAt, String receivedBy, Instant voidedAt,
                      String voidedBy) {

    public Payment {
        if (method == null) {
            throw new InvalidTripException("Indica cómo pagó: efectivo o transferencia.");
        }
    }

    public boolean isVoided() {
        return voidedAt != null;
    }

    Payment voided(String user, Instant now) {
        return new Payment(id, method, paidAt, receivedBy, now, user);
    }
}
