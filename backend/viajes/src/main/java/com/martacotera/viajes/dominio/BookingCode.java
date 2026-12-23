package com.martacotera.viajes.dominio;

import java.security.SecureRandom;

/** Codigo que identifica una reserva de uno o varios puestos. Con el, el cliente consulta la suya: no se adivina. */
public final class BookingCode {

    /** Sin letras ni numeros que se confundan al dictarlos: I, L, O, U, 0 y 1. */
    private static final String SYMBOLS = "ABCDEFGHJKMNPQRSTVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private BookingCode() {
    }

    public static String next() {
        StringBuilder code = new StringBuilder("VM-");
        for (int i = 0; i < 8; i++) {
            code.append(SYMBOLS.charAt(RANDOM.nextInt(SYMBOLS.length())));
        }
        return code.toString();
    }
}
