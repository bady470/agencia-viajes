package com.martacotera.viajes.puertos.entrada;

import com.martacotera.viajes.aplicacion.BookAsCustomerCommand;
import com.martacotera.viajes.dominio.Booking;
import com.martacotera.viajes.dominio.Trip;
import java.util.List;
import java.util.UUID;

/** Lo que puede hacer un cliente sin cuenta. */
public interface CustomerBookingPort {

    /** Solo los viajes que todavia se pueden reservar. */
    List<Trip> openTrips();

    Trip openTrip(UUID tripId);

    Booking book(BookAsCustomerCommand command);

    /** Si se le puede ofrecer recibir la reserva por correo. */
    boolean sendsEmail();

    Booking find(String bookingCode);
}
