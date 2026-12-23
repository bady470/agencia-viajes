package com.martacotera.acceso.puertos.salida;

import com.martacotera.acceso.dominio.UserAccount;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Las dos busquedas "ForUpdate" dejan la cuenta apartada hasta que termine la transaccion. */
public interface UserAccountRepositoryPort {

    List<UserAccount> findAll();

    Optional<UserAccount> findById(UUID id);

    Optional<UserAccount> findByIdForUpdate(UUID id);

    Optional<UserAccount> findByUsernameForUpdate(String username);

    void save(UserAccount user);
}
