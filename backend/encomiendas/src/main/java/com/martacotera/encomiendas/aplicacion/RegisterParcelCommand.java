package com.martacotera.encomiendas.aplicacion;

import com.martacotera.encomiendas.dominio.ParcelDetails;

public record RegisterParcelCommand(ParcelDetails details, boolean paid, String user) {
}
