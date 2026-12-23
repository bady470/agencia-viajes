package com.martacotera.cobros.infraestructura.configuracion;

import com.martacotera.cobros.aplicacion.PaymentInfoUseCase;
import com.martacotera.cobros.infraestructura.salida.persistencia.JdbcPaymentInfoRepositoryAdapter;
import com.martacotera.cobros.puertos.entrada.PaymentInfoPort;
import com.martacotera.cobros.puertos.salida.PaymentInfoRepositoryPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;

@Configuration(proxyBeanMethods = false)
public class CobrosConfiguration {

    @Bean
    PaymentInfoRepositoryPort paymentInfoRepositoryPort(JdbcClient jdbc) {
        return new JdbcPaymentInfoRepositoryAdapter(jdbc);
    }

    @Bean
    PaymentInfoPort paymentInfoPort(PaymentInfoRepositoryPort repository) {
        return new PaymentInfoUseCase(repository);
    }
}
