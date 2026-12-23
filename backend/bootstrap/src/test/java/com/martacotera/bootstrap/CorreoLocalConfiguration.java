package com.martacotera.bootstrap;

import com.martacotera.acceso.infraestructura.salida.notificaciones.SmtpPasswordMailAdapter;
import com.martacotera.acceso.puertos.salida.PasswordMailPort;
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
    PasswordMailPort consoleMailPort(@Value("${acceso.panel-url}") String panelUrl) {
        return (user, password) -> LoggerFactory.getLogger("CORREO").info("Para {}:\n{}", user.email(),
            SmtpPasswordMailAdapter.text(user, password, panelUrl));
    }
}
