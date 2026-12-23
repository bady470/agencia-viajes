package com.martacotera.acceso.dominio;

import java.time.Instant;

public record AccessToken(String value, Instant expiresAt) {
}
