package com.martacotera.encomiendas.dominio;

/** El cambio pedido no corresponde al estado actual de la encomienda. */
public class ParcelConflictException extends ParcelException {

    public ParcelConflictException(String message) {
        super(message);
    }
}
