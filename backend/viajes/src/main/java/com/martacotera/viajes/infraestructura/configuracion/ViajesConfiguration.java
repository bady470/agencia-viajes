package com.martacotera.viajes.infraestructura.configuracion;

import com.martacotera.viajes.aplicacion.BoardingPointUseCase;
import com.martacotera.viajes.aplicacion.CustomerBookingUseCase;
import com.martacotera.viajes.aplicacion.ReservationUseCase;
import com.martacotera.viajes.aplicacion.TripScheduleUseCase;
import com.martacotera.viajes.infraestructura.salida.notificaciones.SmtpBookingMailAdapter;
import com.martacotera.viajes.infraestructura.salida.persistencia.JdbcBoardingPointRepositoryAdapter;
import com.martacotera.viajes.infraestructura.salida.persistencia.JdbcTripRepositoryAdapter;
import com.martacotera.viajes.puertos.entrada.BoardingPointPort;
import com.martacotera.viajes.puertos.entrada.CustomerBookingPort;
import com.martacotera.viajes.puertos.entrada.ReservationPort;
import com.martacotera.viajes.puertos.entrada.TripSchedulePort;
import com.martacotera.viajes.puertos.salida.BoardingPointRepositoryPort;
import com.martacotera.viajes.puertos.salida.BookingMailPort;
import com.martacotera.viajes.puertos.salida.TripRepositoryPort;
import java.time.Clock;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mail.javamail.JavaMailSender;

@Configuration(proxyBeanMethods = false)
public class ViajesConfiguration {

    @Bean
    TripRepositoryPort tripRepositoryPort(JdbcClient jdbc) {
        return new JdbcTripRepositoryAdapter(jdbc);
    }

    @Bean
    BoardingPointRepositoryPort boardingPointRepositoryPort(JdbcClient jdbc) {
        return new JdbcBoardingPointRepositoryAdapter(jdbc);
    }

    @Bean
    BookingMailPort bookingMailPort(JavaMailSender sender, @Value("${viajes.mail-from:}") String from,
                                    @Value("${viajes.site-url}") String siteUrl) {
        return new SmtpBookingMailAdapter(sender, from, siteUrl);
    }

    @Bean
    TripSchedulePort tripSchedulePort(TripRepositoryPort trips) {
        return new TripScheduleUseCase(trips, Clock.systemUTC());
    }

    @Bean
    ReservationPort reservationPort(TripRepositoryPort trips) {
        return new ReservationUseCase(trips, Clock.systemUTC());
    }

    @Bean
    CustomerBookingPort customerBookingPort(TripRepositoryPort trips, BoardingPointRepositoryPort points,
                                            BookingMailPort mail,
                                            @Value("${viajes.plazo-de-pago:12h}") Duration hold) {
        return new CustomerBookingUseCase(trips, points, mail, hold, Clock.systemUTC());
    }

    @Bean
    BoardingPointPort boardingPointPort(BoardingPointRepositoryPort points) {
        return new BoardingPointUseCase(points);
    }
}
