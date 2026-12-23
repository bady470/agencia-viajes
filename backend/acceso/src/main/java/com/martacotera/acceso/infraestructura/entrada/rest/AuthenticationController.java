package com.martacotera.acceso.infraestructura.entrada.rest;

import com.martacotera.acceso.aplicacion.ChangePasswordCommand;
import com.martacotera.acceso.aplicacion.LoginCommand;
import com.martacotera.acceso.dominio.Role;
import com.martacotera.acceso.dominio.Session;
import com.martacotera.acceso.infraestructura.entrada.seguridad.SessionAuthenticationConverter;
import com.martacotera.acceso.puertos.entrada.AuthenticationPort;
import java.time.Instant;
import java.util.UUID;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
class AuthenticationController {

    record LoginRequest(String username, String password) {
    }

    record PasswordRequest(String currentPassword, String newPassword) {
    }

    record SessionResponse(String token, Instant expiresAt, String name, Role role, boolean mustChangePassword) {

        static SessionResponse from(Session session) {
            return new SessionResponse(session.token().value(), session.token().expiresAt(), session.user().name(),
                session.user().role(), session.user().mustChangePassword());
        }
    }

    private final AuthenticationPort authentication;

    AuthenticationController(AuthenticationPort authentication) {
        this.authentication = authentication;
    }

    @PostMapping("/login")
    SessionResponse login(@RequestBody LoginRequest request) {
        return SessionResponse.from(
            authentication.login(new LoginCommand(request.username(), request.password())));
    }

    @PostMapping("/password")
    SessionResponse changePassword(@RequestBody PasswordRequest request, JwtAuthenticationToken session) {
        UUID user = UUID.fromString(session.getToken().getClaimAsString(SessionAuthenticationConverter.USER_ID));
        return SessionResponse.from(authentication.changePassword(
            new ChangePasswordCommand(user, request.currentPassword(), request.newPassword())));
    }
}
