package com.martacotera.viajes.infraestructura.entrada.rest;

import com.martacotera.viajes.aplicacion.ChangeTripCommand;
import com.martacotera.viajes.puertos.entrada.TripSchedulePort;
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
@RequestMapping("/api/v1/trips")
class TripController {

    private final TripSchedulePort schedule;

    TripController(TripSchedulePort schedule) {
        this.schedule = schedule;
    }

    @GetMapping
    List<TripSummaryResponse> list() {
        return schedule.list().stream().map(TripSummaryResponse::from).toList();
    }

    @GetMapping("/accounts")
    List<TripAccountResponse> accounts() {
        return schedule.list().stream().map(TripAccountResponse::from).toList();
    }

    @GetMapping("/{id}")
    TripResponse get(@PathVariable UUID id) {
        return TripResponse.from(schedule.get(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    TripResponse create(@RequestBody TripRequest request) {
        return TripResponse.from(schedule.schedule(request.toDetails()));
    }

    @PutMapping("/{id}")
    TripResponse change(@PathVariable UUID id, @RequestBody TripRequest request) {
        return TripResponse.from(schedule.change(new ChangeTripCommand(id, request.toDetails())));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable UUID id) {
        schedule.delete(id);
    }
}
