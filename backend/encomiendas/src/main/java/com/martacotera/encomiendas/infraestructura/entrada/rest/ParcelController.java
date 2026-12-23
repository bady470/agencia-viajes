package com.martacotera.encomiendas.infraestructura.entrada.rest;

import com.martacotera.encomiendas.aplicacion.ChangeParcelCommand;
import com.martacotera.encomiendas.aplicacion.ChangeParcelPaymentCommand;
import com.martacotera.encomiendas.aplicacion.ChangeParcelStatusCommand;
import com.martacotera.encomiendas.aplicacion.RegisterParcelCommand;
import com.martacotera.encomiendas.puertos.entrada.ParcelPort;
import java.security.Principal;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/parcels")
class ParcelController {

    private final ParcelPort parcels;

    ParcelController(ParcelPort parcels) {
        this.parcels = parcels;
    }

    @GetMapping
    List<ParcelResponse> list() {
        return parcels.list().stream().map(ParcelResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ParcelResponse register(@RequestBody ParcelRequest r, Principal user) {
        return ParcelResponse.from(parcels.register(
            new RegisterParcelCommand(r.toDetails(), Boolean.TRUE.equals(r.paid()), user.getName())));
    }

    @PutMapping("/{id}")
    ParcelResponse change(@PathVariable UUID id, @RequestBody ParcelRequest r) {
        return ParcelResponse.from(parcels.change(new ChangeParcelCommand(id, r.toDetails())));
    }

    @PutMapping("/{id}/status")
    ParcelResponse changeStatus(@PathVariable UUID id, @RequestBody ParcelStatusRequest r) {
        return ParcelResponse.from(parcels.changeStatus(new ChangeParcelStatusCommand(id, r.status())));
    }

    @PostMapping("/{id}/payment")
    ParcelResponse pay(@PathVariable UUID id, Principal user) {
        return ParcelResponse.from(
            parcels.changePayment(new ChangeParcelPaymentCommand(id, true, user.getName())));
    }

    @DeleteMapping("/{id}/payment")
    ParcelResponse removePayment(@PathVariable UUID id, Principal user) {
        return ParcelResponse.from(
            parcels.changePayment(new ChangeParcelPaymentCommand(id, false, user.getName())));
    }
}
