package com.martacotera.acceso.aplicacion;

import com.martacotera.acceso.dominio.InvalidCredentialsException;
import com.martacotera.acceso.dominio.InvalidUserException;
import com.martacotera.acceso.dominio.Session;
import com.martacotera.acceso.dominio.UserAccount;
import com.martacotera.acceso.puertos.entrada.AuthenticationPort;
import com.martacotera.acceso.puertos.salida.PasswordHashPort;
import com.martacotera.acceso.puertos.salida.TokenIssuerPort;
import com.martacotera.acceso.puertos.salida.UserAccountRepositoryPort;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.transaction.annotation.Transactional;

/** El intento fallido debe quedar contado, por eso una credencial incorrecta no deshace la transaccion. */
@Transactional(noRollbackFor = InvalidCredentialsException.class)
public class AuthenticationUseCase implements AuthenticationPort {

    private static final int MIN_PASSWORD = 10;
    /** Limite de bcrypt. */
    private static final int MAX_PASSWORD_BYTES = 72;

    private final UserAccountRepositoryPort users;
    private final PasswordHashPort passwords;
    private final TokenIssuerPort tokens;
    private final Clock clock;
    /** Se compara contra este cuando el usuario no existe: asi la respuesta tarda lo mismo. */
    private final String decoyHash;

    public AuthenticationUseCase(UserAccountRepositoryPort users, PasswordHashPort passwords, TokenIssuerPort tokens,
                                 Clock clock) {
        this.users = users;
        this.passwords = passwords;
        this.tokens = tokens;
        this.clock = clock;
        this.decoyHash = passwords.hash(UUID.randomUUID().toString());
    }

    @Override
    public Session login(LoginCommand command) {
        UserAccount user = users.findByUsernameForUpdate(UserAccount.normalize(command.username())).orElse(null);
        verify(user, command.password());
        return new Session(tokens.issue(user), user);
    }

    @Override
    public Session changePassword(ChangePasswordCommand command) {
        UserAccount user = users.findByIdForUpdate(command.userId()).orElse(null);
        String newPassword = command.newPassword() == null ? "" : command.newPassword();
        if (newPassword.length() < MIN_PASSWORD) {
            throw new InvalidUserException("La contraseña nueva debe tener al menos " + MIN_PASSWORD + " caracteres.");
        }
        if (newPassword.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES) {
            throw new InvalidUserException("La contraseña nueva es demasiado larga.");
        }
        if (newPassword.equals(command.currentPassword())) {
            throw new InvalidUserException("La contraseña nueva debe ser distinta de la actual.");
        }
        verify(user, command.currentPassword());
        user.changePassword(passwords.hash(newPassword));
        users.save(user);
        return new Session(tokens.issue(user), user);
    }

    private void verify(UserAccount user, String password) {
        Instant now = clock.instant();
        boolean matches =
            passwords.matches(password == null ? "" : password, user == null ? decoyHash : user.passwordHash());
        if (user == null || !user.isActive() || user.isLocked(now)) {
            throw new InvalidCredentialsException();
        }
        if (!matches) {
            user.registerFailure(now);
            users.save(user);
            throw new InvalidCredentialsException();
        }
        user.registerSuccess();
        users.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserAccount> userOf(UUID userId, int sessionVersion) {
        return users.findById(userId).filter(u -> u.isActive() && u.sessionVersion() == sessionVersion);
    }

    @Override
    public void createInitialUser(CreateInitialUserCommand command) {
        if (!users.findAll().isEmpty()) {
            return;
        }
        String username = UserAccount.normalize(command.username());
        if (username.isEmpty() || command.password() == null || command.password().length() < MIN_PASSWORD) {
            throw new IllegalStateException("No hay usuarios todavia: define ADMIN_USERNAME y ADMIN_PASSWORD (minimo "
                + MIN_PASSWORD + " caracteres) para crear el primero.");
        }
        users.save(UserAccount.admin(command.username(), passwords.hash(command.password())));
    }
}
