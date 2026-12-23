package com.martacotera.encomiendas.infraestructura.entrada.rest;

import com.martacotera.encomiendas.dominio.Parcel;
import com.martacotera.encomiendas.dominio.ParcelStatus;
import com.martacotera.encomiendas.puertos.entrada.ParcelPort;
import java.time.Instant;
import java.time.LocalDate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Rastreo sin cuenta. Las guias son consecutivas y se pueden adivinar: por eso no dice quien envia, quien recibe, que
 * es ni cuanto vale.
 */
@RestController
@RequestMapping("/api/v1/public/parcels")
class ParcelTrackingController {

    record TrackingResponse(String trackingCode, ParcelStatus status, String destination, LocalDate departureDate,
                            Instant deliveredAt) {
    }

    private final ParcelPort parcels;

    ParcelTrackingController(ParcelPort parcels) {
        this.parcels = parcels;
    }

    @GetMapping("/{code}")
    TrackingResponse track(@PathVariable String code) {
        Parcel p = parcels.track(code);
        return new TrackingResponse(p.trackingCode(), p.status(), p.details().destination(),
            p.details().departureDate(), p.deliveredAt());
    }
}
