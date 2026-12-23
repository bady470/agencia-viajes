package com.martacotera.viajes.dominio;

import java.util.UUID;

/** Un lugar donde el bus recoge pasajeros. El detalle dice como llegar o a que hora estar. */
public record BoardingPoint(UUID id, String name, String detail) {

    public BoardingPoint {
        name = name == null ? "" : name.strip();
        detail = detail == null ? "" : detail.strip();
        if (name.isEmpty()) {
            throw new InvalidTripException("Escribe el nombre del punto de recogida.");
        }
        if (name.length() > 120 || detail.length() > 200) {
            throw new InvalidTripException("El nombre o el detalle del punto es demasiado largo.");
        }
    }
}
