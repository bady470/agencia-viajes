package com.martacotera.viajes.infraestructura.salida.notificaciones;

import com.martacotera.viajes.dominio.Booking;
import com.martacotera.viajes.dominio.ContactEmail;
import com.martacotera.viajes.dominio.Reservation;
import com.martacotera.viajes.dominio.TripDetails;
import com.martacotera.viajes.puertos.salida.BookingMailPort;
import java.text.NumberFormat;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

public class SmtpBookingMailAdapter implements BookingMailPort {

    private static final Logger LOG = LoggerFactory.getLogger(SmtpBookingMailAdapter.class);
    private static final Locale COLOMBIA = Locale.forLanguageTag("es-CO");
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", COLOMBIA);
    private static final DateTimeFormatter HOUR = DateTimeFormatter.ofPattern("h:mm a", COLOMBIA);

    private final JavaMailSender sender;
    private final String from;
    private final String siteUrl;

    public SmtpBookingMailAdapter(JavaMailSender sender, String from, String siteUrl) {
        this.sender = sender;
        this.from = from;
        this.siteUrl = siteUrl;
    }

    @Override
    public boolean isEnabled() {
        return from != null && !from.isBlank();
    }

    @Override
    public void sendBooking(Booking booking, ContactEmail email) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(email.value());
        message.setSubject("Tu reserva " + booking.code() + " en Viajes Marta Cotera");
        message.setText(text(booking, siteUrl));
        // En otro hilo: el cliente no espera a que responda el servidor de correo.
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                Thread.ofVirtual().name("correo-reserva").start(() -> send(message, booking.code()));
            }
        });
    }

    private void send(SimpleMailMessage message, String code) {
        try {
            sender.send(message);
        } catch (MailException e) {
            LOG.error("No salio el correo de la reserva {}", code, e);
        }
    }

    /** Sin nada escrito por el cliente: como no pide cuenta, alguien podria usarlo para mandar mensajes a otros. */
    public static String text(Booking booking, String siteUrl) {
        TripDetails trip = booking.trip().details();
        Reservation first = booking.reservations().getFirst();
        String seats = booking.reservations().stream().map(Reservation::seat).sorted().map(String::valueOf)
            .collect(Collectors.joining(", "));
        long total = booking.reservations().stream().mapToLong(Reservation::fare).sum();
        String hour = trip.time() == null ? "por confirmar" : HOUR.format(trip.time());
        String point = first.passenger().boardingPoint().isEmpty() ? "" : "Te recogemos en: "
            + first.passenger().boardingPoint() + "\n";
        var limit = first.expiresAt().atZone(ZoneId.of("America/Bogota"));
        return """
            Hola:

            Ya apartamos tus puestos. Falta el pago para confirmar el viaje.

            Código: %s
            Destino: %s
            Fecha: %s
            Hora: %s
            Puestos: %s
            %sTotal por pagar: $%s

            Te guardamos los puestos hasta el %s, %s

            Paga y consulta tu reserva aquí:
            %s/reserva/%s

            Viajes Marta Cotera
            """.formatted(booking.code(), trip.destination(), DAY.format(trip.date()), hour, seats, point,
            NumberFormat.getIntegerInstance(COLOMBIA).format(total), DAY.format(limit), HOUR.format(limit), siteUrl,
            booking.code());
    }
}
