package com.martacotera.encomiendas.dominio;

/** Un dato de la encomienda no es valido. */
public class InvalidParcelException extends ParcelException {

    public InvalidParcelException(String message) {
        super(message);
    }
}
