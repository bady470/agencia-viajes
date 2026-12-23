package com.martacotera.encomiendas.aplicacion;

import com.martacotera.encomiendas.dominio.ParcelDetails;
import java.util.UUID;

public record ChangeParcelCommand(UUID id, ParcelDetails details) {
}
