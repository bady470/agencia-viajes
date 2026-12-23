package com.martacotera.encomiendas.aplicacion;

import com.martacotera.encomiendas.dominio.Parcel;
import com.martacotera.encomiendas.dominio.ParcelNotFoundException;
import com.martacotera.encomiendas.puertos.entrada.ParcelPort;
import com.martacotera.encomiendas.puertos.salida.ParcelRepositoryPort;
import java.time.Clock;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.function.Consumer;
import org.springframework.transaction.annotation.Transactional;

@Transactional
public class ParcelUseCase implements ParcelPort {

    private final ParcelRepositoryPort parcels;
    private final Clock clock;

    public ParcelUseCase(ParcelRepositoryPort parcels, Clock clock) {
        this.parcels = parcels;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Parcel> list() {
        return parcels.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Parcel track(String trackingCode) {
        return parcels.findByTrackingCode(trackingCode.strip().toUpperCase(Locale.ROOT))
            .orElseThrow(() -> new ParcelNotFoundException("No encontramos una encomienda con esa guía."));
    }

    @Override
    public Parcel register(RegisterParcelCommand command) {
        Parcel parcel = Parcel.register(parcels.nextNumber(), command.details(), command.paid(), command.user(),
            clock.instant());
        parcels.save(parcel);
        return parcel;
    }

    @Override
    public Parcel change(ChangeParcelCommand command) {
        return change(command.id(), parcel -> parcel.changeDetails(command.details()));
    }

    @Override
    public Parcel changeStatus(ChangeParcelStatusCommand command) {
        return change(command.id(), parcel -> parcel.changeStatus(command.status(), clock.instant()));
    }

    @Override
    public Parcel changePayment(ChangeParcelPaymentCommand command) {
        return change(command.id(), parcel -> parcel.changePaid(command.paid(), command.user(), clock.instant()));
    }

    private Parcel change(UUID id, Consumer<Parcel> operation) {
        Parcel parcel = parcels.findByIdForUpdate(id)
            .orElseThrow(() -> new ParcelNotFoundException("Esa encomienda no existe."));
        operation.accept(parcel);
        parcels.save(parcel);
        return parcel;
    }
}
