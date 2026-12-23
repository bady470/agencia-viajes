package com.martacotera.viajes.infraestructura.entrada.rest;

import com.martacotera.viajes.dominio.TripDetails;
import java.time.LocalDate;
import java.time.LocalTime;

record TripRequest(LocalDate date, LocalTime time, String origin, String destination, int seatCount, long fare) {

    TripDetails toDetails() {
        return new TripDetails(date, time, origin, destination, seatCount, fare);
    }
}
