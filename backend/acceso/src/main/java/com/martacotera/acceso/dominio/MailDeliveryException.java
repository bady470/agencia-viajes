package com.martacotera.acceso.dominio;

/** No se pudo entregar un correo. */
public class MailDeliveryException extends RuntimeException {

    public MailDeliveryException(String message) {
        super(message);
    }
}
