package com.martacotera.encomiendas.puertos.salida;

import com.martacotera.encomiendas.dominio.Parcel;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ParcelRepositoryPort {

    /** El siguiente consecutivo de guia. Nunca se repite, aunque registren dos personas a la vez. */
    long nextNumber();

    /** De la mas reciente a la mas vieja. */
    List<Parcel> findAll();

    /** Deja la encomienda apartada hasta que termine la transaccion. */
    Optional<Parcel> findByIdForUpdate(UUID id);

    Optional<Parcel> findByTrackingCode(String code);

    void save(Parcel parcel);
}
