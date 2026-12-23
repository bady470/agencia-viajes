package com.martacotera.viajes.dominio;

/** Quien viaja y donde lo recogen. Solo el nombre es obligatorio cuando reserva alguien del equipo. */
public record Passenger(String name, String document, String phone, String boardingPoint) {

    private static final int MAX = 120;

    public Passenger {
        name = clean(name);
        document = clean(document);
        phone = clean(phone);
        boardingPoint = clean(boardingPoint);
        if (name.isEmpty()) {
            throw new InvalidTripException("Escribe el nombre de cada pasajero.");
        }
    }

    /** Un cliente reserva solo: sin cedula ni telefono no habria como identificarlo ni avisarle. */
    void requireComplete() {
        if (document.isEmpty()) {
            throw new InvalidTripException("Escribe la cédula o el documento de cada pasajero.");
        }
        if (phone.replaceAll("\\D", "").length() < 7) {
            throw new InvalidTripException("Escribe un teléfono válido para avisarte.");
        }
    }

    private static String clean(String value) {
        String text = value == null ? "" : value.strip();
        if (text.length() > MAX) {
            throw new InvalidTripException("Los datos del pasajero no pueden pasar de " + MAX + " letras.");
        }
        return text;
    }
}
