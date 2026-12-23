package com.martacotera.viajes.puertos.entrada;

import com.martacotera.viajes.aplicacion.BookSeatsCommand;
import com.martacotera.viajes.aplicacion.ChangePassengerCommand;
import com.martacotera.viajes.aplicacion.RegisterPaymentCommand;
import com.martacotera.viajes.aplicacion.ReleaseSeatsCommand;
import com.martacotera.viajes.aplicacion.VoidPaymentCommand;
import com.martacotera.viajes.dominio.Trip;

/** Los puestos de un viaje, manejados por el equipo. Cada operacion devuelve el viaje como quedo. */
public interface ReservationPort {

    Trip book(BookSeatsCommand command);

    Trip changePassenger(ChangePassengerCommand command);

    Trip registerPayment(RegisterPaymentCommand command);

    Trip voidPayment(VoidPaymentCommand command);

    Trip release(ReleaseSeatsCommand command);
}
