package com.martacotera.encomiendas.infraestructura.configuracion;

import com.martacotera.encomiendas.aplicacion.ParcelUseCase;
import com.martacotera.encomiendas.infraestructura.salida.persistencia.JdbcParcelRepositoryAdapter;
import com.martacotera.encomiendas.puertos.entrada.ParcelPort;
import com.martacotera.encomiendas.puertos.salida.ParcelRepositoryPort;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;

@Configuration(proxyBeanMethods = false)
public class EncomiendasConfiguration {

    @Bean
    ParcelRepositoryPort parcelRepositoryPort(JdbcClient jdbc) {
        return new JdbcParcelRepositoryAdapter(jdbc);
    }

    @Bean
    ParcelPort parcelPort(ParcelRepositoryPort parcels) {
        return new ParcelUseCase(parcels, Clock.systemUTC());
    }
}
