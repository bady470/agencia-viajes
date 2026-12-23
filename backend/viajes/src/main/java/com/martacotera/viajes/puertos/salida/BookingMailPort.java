package com.martacotera.viajes.puertos.salida;

import com.martacotera.viajes.dominio.Booking;
import com.martacotera.viajes.dominio.ContactEmail;

public interface BookingMailPort {

    /** Falso mientras el negocio no haya configurado una cuenta de correo. */
    boolean isEnabled();

    /** Sale cuando la reserva ya quedo guardada, y si falla no la afecta. */
    void sendBooking(Booking booking, ContactEmail email);
}
