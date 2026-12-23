package com.martacotera.encomiendas.dominio;

/** El recorrido de una encomienda, en orden. */
public enum ParcelStatus {
    RECEIVED,
    IN_TRANSIT,
    DELIVERED;

    /** Un paso adelante, o uno atras para corregir un toque equivocado. */
    boolean canChangeTo(ParcelStatus next) {
        return Math.abs(next.ordinal() - ordinal()) == 1;
    }
}
