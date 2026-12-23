package com.martacotera.encomiendas.dominio;

/** La encomienda pedida no existe. */
public class ParcelNotFoundException extends ParcelException {

    public ParcelNotFoundException(String message) {
        super(message);
    }
}
