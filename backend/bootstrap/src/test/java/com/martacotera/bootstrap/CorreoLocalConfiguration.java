package com.martacotera.bootstrap;

import com.martacotera.acceso.infraestructura.salida.notificaciones.SmtpPasswordMailAdapter;
import com.martacotera.acceso.puertos.salida.PasswordMailPort;
import com.martacotera.viajes.dominio.Booking;
import com.martacotera.viajes.dominio.ContactEmail;
import com.martacotera.viajes.infraestructura.salida.notificaciones.SmtpBookingMailAdapter;
import com.martacotera.viajes.puertos.salida.BookingMailPort;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

/** En el equipo de desarrollo los correos no salen: se muestran en la consola del backend. */
@Profile("local")
@Configuration(proxyBeanMethods = false)
class CorreoLocalConfiguration {

    @Bean
    @Primary
    BookingMailPort consoleBookingMailPort(@Value("${viajes.site-url}") String siteUrl) {
        return new BookingMailPort() {
            @Override
            public boolean isEnabled() {
                return true;
            }

            @Override
            public void sendBooking(Booking booking, ContactEmail email) {
                LoggerFactory.getLogger("CORREO").info("Para {}:\n{}", email.value(),
                    SmtpBookingMailAdapter.text(booking, siteUrl));
            }
        };
    }

    @Bean
    @Primary
    PasswordMailPort consoleMailPort(@Value("${acceso.panel-url}") String panelUrl) {
        return (user, password) -> LoggerFactory.getLogger("CORREO").info("Para {}:\n{}", user.email(),
            SmtpPasswordMailAdapter.text(user, password, panelUrl));
    }
}
