package com.martacotera.cobros.dominio;

/** Un dato de pago o la imagen del QR no es valido. */
public class InvalidPaymentInfoException extends RuntimeException {

    public InvalidPaymentInfoException(String message) {
        super(message);
    }
}
