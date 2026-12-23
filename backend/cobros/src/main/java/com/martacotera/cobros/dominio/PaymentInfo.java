package com.martacotera.cobros.dominio;

/** A donde pagan los clientes y a que WhatsApp mandan el comprobante. Todo es opcional menos el WhatsApp. */
public record PaymentInfo(String holder, String nequi, String key, String whatsapp) {

    public PaymentInfo {
        holder = clean(holder);
        key = clean(key);
        nequi = phone(nequi, "El número de Nequi debe ser un celular de 10 dígitos.");
        whatsapp = phone(whatsapp, "El WhatsApp debe ser un celular de 10 dígitos.");
        if (whatsapp.isEmpty()) {
            throw new InvalidPaymentInfoException("Escribe el WhatsApp donde te mandan los comprobantes.");
        }
    }

    private static String clean(String value) {
        String text = value == null ? "" : value.strip();
        if (text.length() > 120) {
            throw new InvalidPaymentInfoException("Los datos de pago no pueden pasar de 120 letras.");
        }
        return text;
    }

    private static String phone(String value, String error) {
        String digits = value == null ? "" : value.replaceAll("[\\s-]", "");
        if (!digits.isEmpty() && !digits.matches("3\\d{9}")) {
            throw new InvalidPaymentInfoException(error);
        }
        return digits;
    }
}
