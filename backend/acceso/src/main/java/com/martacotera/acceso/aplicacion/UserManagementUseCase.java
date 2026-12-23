package com.martacotera.acceso.aplicacion;

import com.martacotera.acceso.dominio.Role;
import com.martacotera.acceso.dominio.TemporaryPassword;
import com.martacotera.acceso.dominio.UserAccount;
import com.martacotera.acceso.dominio.UserConflictException;
import com.martacotera.acceso.dominio.UserNotFoundException;
import com.martacotera.acceso.puertos.entrada.UserManagementPort;
import com.martacotera.acceso.puertos.salida.PasswordHashPort;
import com.martacotera.acceso.puertos.salida.PasswordMailPort;
import com.martacotera.acceso.puertos.salida.UserAccountRepositoryPort;
import java.util.List;
import java.util.UUID;
import org.springframework.transaction.annotation.Transactional;

/** El correo se manda dentro de la transaccion: si falla, se deshace el cambio y nadie queda con una clave perdida. */
@Transactional
public class UserManagementUseCase implements UserManagementPort {

    private final UserAccountRepositoryPort users;
    private final PasswordHashPort passwords;
    private final PasswordMailPort mail;

    public UserManagementUseCase(UserAccountRepositoryPort users, PasswordHashPort passwords, PasswordMailPort mail) {
        this.users = users;
        this.passwords = passwords;
        this.mail = mail;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserAccount> list() {
        return users.findAll();
    }

    @Override
    public UserAccount create(CreateAssistantCommand command) {
        String password = TemporaryPassword.next();
        UserAccount user = UserAccount.assistant(command.name(), command.email(), passwords.hash(password));
        if (users.findByUsernameForUpdate(user.username()).isPresent()) {
            throw new UserConflictException("Ya hay un usuario con ese correo.");
        }
        users.save(user);
        mail.sendTemporaryPassword(user, password);
        return user;
    }

    @Override
    public UserAccount resetPassword(UUID id) {
        UserAccount user = assistant(id);
        String password = TemporaryPassword.next();
        user.resetPassword(passwords.hash(password));
        users.save(user);
        mail.sendTemporaryPassword(user, password);
        return user;
    }

    @Override
    public UserAccount changeActive(UUID id, boolean active) {
        UserAccount user = assistant(id);
        user.changeActive(active);
        users.save(user);
        return user;
    }

    private UserAccount assistant(UUID id) {
        return users.findByIdForUpdate(id).filter(u -> u.role() == Role.ASSISTANT)
            .orElseThrow(() -> new UserNotFoundException("Ese ayudante no existe."));
    }
}
