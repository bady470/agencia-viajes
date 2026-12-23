package com.martacotera.viajes.dominio;

/** Correo donde el cliente recibe su reserva. No se guarda: solo se usa para ese envio. */
public record ContactEmail(String value) {

    public ContactEmail {
        value = value.strip();
        if (value.length() > 120 || !value.matches("[^\\s@,;<>]+@[^\\s@,;<>]+\\.[^\\s@,;<>]+")) {
            throw new InvalidTripException("Escribe un correo válido.");
        }
    }

    /** Es opcional: nulo si no escribio ninguno. */
    public static ContactEmail ofNullable(String value) {
        return value == null || value.isBlank() ? null : new ContactEmail(value);
    }
}
