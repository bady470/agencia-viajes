package com.martacotera.encomiendas.dominio;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Lo que se digita de una encomienda. El peso es opcional: no todo se pesa. El valor va en pesos. */
public record ParcelDetails(Contact sender, Contact recipient, String destination, LocalDate departureDate,
                            String description, BigDecimal weightKg, long price) {

    private static final long MAX_PRICE = 50_000_000;
    private static final BigDecimal MAX_WEIGHT = new BigDecimal("10000");

    public ParcelDetails {
        destination = destination == null ? "" : destination.strip();
        description = description == null ? "" : description.strip();
        if (destination.isEmpty()) {
            throw new InvalidParcelException("Escribe el destino de la encomienda.");
        }
        if (description.isEmpty()) {
            throw new InvalidParcelException("Describe qué se envía.");
        }
        if (destination.length() > 120 || description.length() > 300) {
            throw new InvalidParcelException("El destino o la descripción es demasiado largo.");
        }
        if (departureDate == null) {
            throw new InvalidParcelException("Elige la fecha en que sale el camión.");
        }
        if (weightKg != null && (weightKg.signum() <= 0 || weightKg.compareTo(MAX_WEIGHT) >= 0)) {
            throw new InvalidParcelException("El peso debe ser mayor que cero y menor que 10.000 kg.");
        }
        if (price < 1 || price > MAX_PRICE) {
            throw new InvalidParcelException("El valor debe estar entre $1 y $50.000.000.");
        }
    }
}
