package com.martacotera.encomiendas.aplicacion;

import java.util.UUID;

public record ChangeParcelPaymentCommand(UUID id, boolean paid, String user) {
}
