package com.martacotera.acceso.puertos.salida;

import com.martacotera.acceso.dominio.AccessToken;
import com.martacotera.acceso.dominio.UserAccount;

public interface TokenIssuerPort {

    AccessToken issue(UserAccount user);
}
