package com.martacotera.encomiendas.dominio;

/** Quien envia o quien recibe. */
public record Contact(String name, String phone) {

    public Contact {
        name = name == null ? "" : name.strip();
        phone = phone == null ? "" : phone.strip();
        if (name.isEmpty()) {
            throw new InvalidParcelException("Escribe quién envía y quién recibe.");
        }
        if (name.length() > 120 || phone.length() > 40) {
            throw new InvalidParcelException("El nombre o el teléfono es demasiado largo.");
        }
    }
}
