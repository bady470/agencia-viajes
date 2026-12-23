package com.martacotera.viajes.infraestructura.entrada.rest;

import com.martacotera.viajes.dominio.SeatRequest;
import java.util.List;

/** Uno o varios puestos que se reservan juntos. */
record SeatsRequest(List<SeatItem> seats) {

    record SeatItem(int seat, String name, String document, String phone, String boardingPoint) {
    }

    List<SeatRequest> toSeats() {
        return seats == null ? List.of() : seats.stream().map(s -> new SeatRequest(s.seat(),
            new PassengerRequest(s.name(), s.document(), s.phone(), s.boardingPoint()).toPassenger())).toList();
    }
}
