package com.martacotera.acceso.infraestructura.salida.seguridad;

import com.martacotera.acceso.dominio.AccessToken;
import com.martacotera.acceso.dominio.UserAccount;
import com.martacotera.acceso.infraestructura.entrada.seguridad.SessionAuthenticationConverter;
import com.martacotera.acceso.puertos.salida.TokenIssuerPort;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import javax.crypto.SecretKey;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

public class JwtTokenIssuerAdapter implements TokenIssuerPort {

    private final JwtEncoder encoder;
    private final Duration duration;
    private final Clock clock;

    public JwtTokenIssuerAdapter(SecretKey key, Duration duration, Clock clock) {
        this.encoder = new NimbusJwtEncoder(new ImmutableSecret<>(key));
        this.duration = duration;
        this.clock = clock;
    }

    @Override
    public AccessToken issue(UserAccount user) {
        Instant now = clock.instant().truncatedTo(ChronoUnit.SECONDS);
        Instant expiresAt = now.plus(duration);
        JwtClaimsSet claims = JwtClaimsSet.builder().subject(user.username())
            .claim(SessionAuthenticationConverter.USER_ID, user.id().toString())
            .claim(SessionAuthenticationConverter.VERSION, user.sessionVersion()).issuedAt(now).expiresAt(expiresAt).build();
        String value = encoder.encode(
            JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        return new AccessToken(value, expiresAt);
    }
}
