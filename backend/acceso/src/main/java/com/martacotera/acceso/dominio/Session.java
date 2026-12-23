package com.martacotera.acceso.dominio;

/** Una sesion recien abierta y de quien es. */
public record Session(AccessToken token, UserAccount user) {
}
