package com.martacotera.acceso.infraestructura.configuracion;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * @param jwtSecret llave con que se firman las sesiones: 32 bytes o mas, en base64
 * @param mailFrom  remitente de los correos; vacio si no hay correo configurado
 * @param panelUrl  direccion del panel que va en los correos
 */
@ConfigurationProperties("acceso")
public record AccesoProperties(String jwtSecret, @DefaultValue("12h") Duration sessionDuration, String adminUsername,
                               String adminPassword, String mailFrom, String panelUrl) {
}
