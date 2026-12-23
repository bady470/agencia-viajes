package com.martacotera.acceso.dominio;

import java.security.SecureRandom;

/** Clave que se manda por correo y que hay que cambiar al entrar. Sin letras ni numeros que se confundan. */
public final class TemporaryPassword {

    private static final String SYMBOLS = "abcdefghjkmnpqrstvwxyz23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private TemporaryPassword() {
    }

    public static String next() {
        StringBuilder password = new StringBuilder();
        for (int i = 0; i < 12; i++) {
            if (i > 0 && i % 4 == 0) {
                password.append('-');
            }
            password.append(SYMBOLS.charAt(RANDOM.nextInt(SYMBOLS.length())));
        }
        return password.toString();
    }
}
