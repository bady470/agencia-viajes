package com.martacotera.acceso.puertos.entrada;

import com.martacotera.acceso.aplicacion.CreateAssistantCommand;
import com.martacotera.acceso.dominio.UserAccount;
import java.util.List;
import java.util.UUID;

/** Los ayudantes del negocio. El administrador no se puede tocar desde aqui, para que no se deje a si mismo por fuera. */
public interface UserManagementPort {

    List<UserAccount> list();

    /** Le manda la clave temporal por correo. Si el correo no sale, el usuario no se crea. */
    UserAccount create(CreateAssistantCommand command);

    /** Le manda otra clave temporal por correo. Si el correo no sale, sigue sirviendo la anterior. */
    UserAccount resetPassword(UUID id);

    UserAccount changeActive(UUID id, boolean active);
}
