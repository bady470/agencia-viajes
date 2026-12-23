package com.martacotera.viajes.infraestructura.entrada.rest;

import com.martacotera.viajes.dominio.Passenger;

record PassengerRequest(String name, String document, String phone, String boardingPoint) {

    Passenger toPassenger() {
        return new Passenger(name, document, phone, boardingPoint);
    }
}
