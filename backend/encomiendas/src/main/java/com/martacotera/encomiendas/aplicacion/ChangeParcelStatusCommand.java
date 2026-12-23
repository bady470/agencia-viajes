package com.martacotera.encomiendas.aplicacion;

import com.martacotera.encomiendas.dominio.ParcelStatus;
import java.util.UUID;

public record ChangeParcelStatusCommand(UUID id, ParcelStatus status) {
}
