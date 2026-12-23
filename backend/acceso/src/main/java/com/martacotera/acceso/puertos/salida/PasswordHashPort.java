package com.martacotera.acceso.puertos.salida;

public interface PasswordHashPort {

    String hash(String password);

    boolean matches(String password, String hash);
}
