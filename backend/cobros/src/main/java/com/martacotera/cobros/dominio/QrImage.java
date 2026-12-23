package com.martacotera.cobros.dominio;

/** La imagen del QR. El tipo se saca del contenido, no de lo que diga quien la sube. */
public record QrImage(String contentType, byte[] content) {

    private static final int MAX_BYTES = 2 * 1024 * 1024;

    public static QrImage of(byte[] content) {
        if (content == null || content.length == 0) {
            throw new InvalidPaymentInfoException("Escoge la imagen del QR.");
        }
        if (content.length > MAX_BYTES) {
            throw new InvalidPaymentInfoException("La imagen pesa más de 2 MB. Toma una captura más pequeña.");
        }
        return new QrImage(typeOf(content), content);
    }

    private static String typeOf(byte[] c) {
        if (starts(c, 0, 0x89, 'P', 'N', 'G')) {
            return "image/png";
        }
        if (starts(c, 0, 0xFF, 0xD8, 0xFF)) {
            return "image/jpeg";
        }
        if (starts(c, 0, 'R', 'I', 'F', 'F') && starts(c, 8, 'W', 'E', 'B', 'P')) {
            return "image/webp";
        }
        throw new InvalidPaymentInfoException("El QR debe ser una imagen PNG, JPG o WebP.");
    }

    private static boolean starts(byte[] content, int from, int... expected) {
        if (content.length < from + expected.length) {
            return false;
        }
        for (int i = 0; i < expected.length; i++) {
            if ((content[from + i] & 0xFF) != expected[i]) {
                return false;
            }
        }
        return true;
    }
}
