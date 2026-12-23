package com.martacotera.encomiendas.puertos.entrada;

import com.martacotera.encomiendas.aplicacion.ChangeParcelCommand;
import com.martacotera.encomiendas.aplicacion.ChangeParcelPaymentCommand;
import com.martacotera.encomiendas.aplicacion.ChangeParcelStatusCommand;
import com.martacotera.encomiendas.aplicacion.RegisterParcelCommand;
import com.martacotera.encomiendas.dominio.Parcel;
import java.util.List;

public interface ParcelPort {

    List<Parcel> list();

    /** Busca por numero de guia, sin importar mayusculas. */
    Parcel track(String trackingCode);

    Parcel register(RegisterParcelCommand command);

    Parcel change(ChangeParcelCommand command);

    Parcel changeStatus(ChangeParcelStatusCommand command);

    Parcel changePayment(ChangeParcelPaymentCommand command);
}
