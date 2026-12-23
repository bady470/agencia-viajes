package com.martacotera.viajes.infraestructura.entrada.rest;

import com.martacotera.viajes.dominio.BoardingPoint;
import com.martacotera.viajes.puertos.entrada.BoardingPointPort;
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
@RequestMapping("/api/v1/boarding-points")
class BoardingPointController {

    record BoardingPointRequest(String name, String detail) {
    }

    private final BoardingPointPort points;

    BoardingPointController(BoardingPointPort points) {
        this.points = points;
    }

    @GetMapping
    List<BoardingPoint> list() {
        return points.list();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    BoardingPoint create(@RequestBody BoardingPointRequest r) {
        return points.create(r.name(), r.detail());
    }

    @PutMapping("/{id}")
    BoardingPoint change(@PathVariable UUID id, @RequestBody BoardingPointRequest r) {
        return points.change(new BoardingPoint(id, r.name(), r.detail()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable UUID id) {
        points.delete(id);
    }
}
