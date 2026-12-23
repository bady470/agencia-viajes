package com.martacotera.acceso.infraestructura.configuracion;

import com.martacotera.acceso.aplicacion.AuthenticationUseCase;
import com.martacotera.acceso.aplicacion.CreateInitialUserCommand;
import com.martacotera.acceso.aplicacion.UserManagementUseCase;
import com.martacotera.acceso.infraestructura.entrada.seguridad.SessionAuthenticationConverter;
import com.martacotera.acceso.infraestructura.salida.notificaciones.SmtpPasswordMailAdapter;
import com.martacotera.acceso.infraestructura.salida.persistencia.JdbcUserAccountRepositoryAdapter;
import com.martacotera.acceso.infraestructura.salida.seguridad.BcryptPasswordHashAdapter;
import com.martacotera.acceso.infraestructura.salida.seguridad.JwtTokenIssuerAdapter;
import com.martacotera.acceso.puertos.entrada.AuthenticationPort;
import com.martacotera.acceso.puertos.entrada.UserManagementPort;
import com.martacotera.acceso.puertos.salida.PasswordHashPort;
import com.martacotera.acceso.puertos.salida.PasswordMailPort;
import com.martacotera.acceso.puertos.salida.TokenIssuerPort;
import com.martacotera.acceso.puertos.salida.UserAccountRepositoryPort;
import java.time.Clock;
import java.util.Base64;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(AccesoProperties.class)
public class AccesoConfiguration {

    @Bean
    SecretKey jwtKey(AccesoProperties properties) {
        byte[] secret = properties.jwtSecret() == null ? new byte[0]
            : Base64.getDecoder().decode(properties.jwtSecret().strip());
        if (secret.length < 32) {
            throw new IllegalStateException("Define JWT_SECRET con 32 bytes o mas en base64: openssl rand -base64 32");
        }
        return new SecretKeySpec(secret, "HmacSHA256");
    }

    @Bean
    JwtDecoder jwtDecoder(SecretKey jwtKey) {
        return NimbusJwtDecoder.withSecretKey(jwtKey).macAlgorithm(MacAlgorithm.HS256).build();
    }

    @Bean
    UserAccountRepositoryPort userAccountRepositoryPort(JdbcClient jdbc) {
        return new JdbcUserAccountRepositoryAdapter(jdbc);
    }

    @Bean
    PasswordHashPort passwordHashPort() {
        return new BcryptPasswordHashAdapter();
    }

    @Bean
    TokenIssuerPort tokenIssuerPort(SecretKey jwtKey, AccesoProperties properties) {
        return new JwtTokenIssuerAdapter(jwtKey, properties.sessionDuration(), Clock.systemUTC());
    }

    @Bean
    AuthenticationPort authenticationPort(UserAccountRepositoryPort users, PasswordHashPort passwords,
                                          TokenIssuerPort tokens) {
        return new AuthenticationUseCase(users, passwords, tokens, Clock.systemUTC());
    }

    @Bean
    PasswordMailPort passwordMailPort(JavaMailSender sender, AccesoProperties properties) {
        return new SmtpPasswordMailAdapter(sender, properties.mailFrom(), properties.panelUrl());
    }

    @Bean
    UserManagementPort userManagementPort(UserAccountRepositoryPort users, PasswordHashPort passwords,
                                          PasswordMailPort mail) {
        return new UserManagementUseCase(users, passwords, mail);
    }

    @Bean
    SessionAuthenticationConverter sessionAuthenticationConverter(AuthenticationPort authentication) {
        return new SessionAuthenticationConverter(authentication);
    }

    @Bean
    ApplicationRunner initialUserRunner(AuthenticationPort authentication, AccesoProperties properties) {
        return args -> authentication.createInitialUser(
            new CreateInitialUserCommand(properties.adminUsername(), properties.adminPassword()));
    }
}
