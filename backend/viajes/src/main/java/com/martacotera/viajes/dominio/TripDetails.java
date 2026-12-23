package com.martacotera.viajes.dominio;

import java.time.LocalDate;
import java.time.LocalTime;

/** Los datos de la salida que se digitan. La hora es opcional: a veces se define dias antes. */
public record TripDetails(LocalDate date, LocalTime time, String origin, String destination, int seatCount, long fare) {

    private static final int MAX_SEATS = 60;
    private static final long MAX_FARE = 10_000_000;

    public TripDetails {
        origin = origin == null ? "" : origin.strip();
        destination = destination == null ? "" : destination.strip();
        if (date == null) {
            throw new InvalidTripException("Elige la fecha del viaje.");
        }
        if (destination.isEmpty()) {
            throw new InvalidTripException("Escribe el destino del viaje.");
        }
        if (origin.length() > 120 || destination.length() > 120) {
            throw new InvalidTripException("El origen y el destino no pueden pasar de 120 letras.");
        }
        if (seatCount < 1 || seatCount > MAX_SEATS) {
            throw new InvalidTripException("El bus debe tener entre 1 y " + MAX_SEATS + " puestos.");
        }
        if (fare < 1 || fare > MAX_FARE) {
            throw new InvalidTripException("El precio debe estar entre $1 y $10.000.000.");
        }
    }
}
