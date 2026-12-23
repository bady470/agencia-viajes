package com.martacotera.acceso.infraestructura.entrada.seguridad;

import com.martacotera.acceso.dominio.UserAccount;
import com.martacotera.acceso.puertos.entrada.AuthenticationPort;
import java.util.List;
import java.util.UUID;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

/**
 * Quien hace la peticion y que puede hacer, consultado en cada una: asi desactivar a alguien lo saca de inmediato.
 *
 * <p>Con la clave temporal solo se tiene {@link #PASSWORD_CHANGE}, que no alcanza sino para cambiarla.
 */
public class SessionAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    public static final String USER_ID = "uid";
    public static final String VERSION = "ver";
    public static final String PASSWORD_CHANGE = "ROLE_PASSWORD_CHANGE";

    private final AuthenticationPort authentication;

    public SessionAuthenticationConverter(AuthenticationPort authentication) {
        this.authentication = authentication;
    }

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        String id = jwt.getClaimAsString(USER_ID);
        Object version = jwt.getClaim(VERSION);
        if (id == null || !(version instanceof Number number)) {
            throw new InvalidBearerTokenException("Sesion no valida");
        }
        UserAccount user = authentication.userOf(UUID.fromString(id), number.intValue())
            .orElseThrow(() -> new InvalidBearerTokenException("Sesion cerrada"));
        String authority = user.mustChangePassword() ? PASSWORD_CHANGE : "ROLE_" + user.role().name();
        return new JwtAuthenticationToken(jwt, List.of(new SimpleGrantedAuthority(authority)), user.name());
    }
}
