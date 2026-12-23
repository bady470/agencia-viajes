package com.martacotera.acceso.puertos.salida;

import com.martacotera.acceso.dominio.UserAccount;

public interface PasswordMailPort {

    /** @throws com.martacotera.acceso.dominio.MailDeliveryException si el correo no salio */
    void sendTemporaryPassword(UserAccount user, String password);
}
