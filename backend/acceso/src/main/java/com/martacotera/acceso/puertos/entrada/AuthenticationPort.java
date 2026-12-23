package com.martacotera.acceso.puertos.entrada;

import com.martacotera.acceso.aplicacion.ChangePasswordCommand;
import com.martacotera.acceso.aplicacion.CreateInitialUserCommand;
import com.martacotera.acceso.aplicacion.LoginCommand;
import com.martacotera.acceso.dominio.Session;
import com.martacotera.acceso.dominio.UserAccount;
import java.util.Optional;
import java.util.UUID;

public interface AuthenticationPort {

    Session login(LoginCommand command);

    /** Cierra las demas sesiones de la persona y abre una nueva. */
    Session changePassword(ChangePasswordCommand command);

    /** El usuario de una sesion, solo si sigue activo y la sesion no quedo vieja. */
    Optional<UserAccount> userOf(UUID userId, int sessionVersion);

    /** Crea el administrador si todavia no hay ningun usuario; si ya hay, no hace nada. */
    void createInitialUser(CreateInitialUserCommand command);
}
