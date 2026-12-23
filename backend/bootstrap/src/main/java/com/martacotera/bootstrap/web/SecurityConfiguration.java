package com.martacotera.bootstrap.web;

import com.martacotera.acceso.infraestructura.entrada.seguridad.SessionAuthenticationConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Quien puede hacer que, en un solo lugar. Vive aqui porque es lo unico que conoce las rutas de todos los modulos.
 *
 * <p>Sin cookies no hay CSRF que evitar: la sesion viaja en la cabecera.
 */
@Configuration(proxyBeanMethods = false)
public class SecurityConfiguration {

    private static final String ADMIN = "ADMIN";

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, SessionAuthenticationConverter sessions)
        throws Exception {
        return http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(requests -> requests
                // Los clientes, sin cuenta
                .requestMatchers("/api/v1/public/**", "/error").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/v1/auth/login").permitAll()
                // Tambien con la clave temporal
                .requestMatchers(HttpMethod.POST, "/api/v1/auth/password").authenticated()
                // Solo el administrador
                .requestMatchers("/api/v1/users/**", "/api/v1/payment-info/**").hasRole(ADMIN)
                .requestMatchers(HttpMethod.GET, "/api/v1/trips/accounts", "/api/v1/trips/payments").hasRole(ADMIN)
                .requestMatchers(HttpMethod.POST, "/api/v1/trips", "/api/v1/trips/*/voided-payments",
                    "/api/v1/trips/*/released-seats", "/api/v1/boarding-points").hasRole(ADMIN)
                .requestMatchers(HttpMethod.PUT, "/api/v1/trips/*", "/api/v1/boarding-points/*").hasRole(ADMIN)
                .requestMatchers(HttpMethod.DELETE, "/api/v1/**").hasRole(ADMIN)
                // Lo demas, el administrador y sus ayudantes
                .requestMatchers("/api/**").hasAnyRole(ADMIN, "ASSISTANT")
                // Fuera de /api solo hay archivos de la pagina
                .anyRequest().permitAll())
            .oauth2ResourceServer(server -> server.jwt(jwt -> jwt.jwtAuthenticationConverter(sessions)))
            .build();
    }
}
