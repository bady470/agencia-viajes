package com.martacotera.viajes.aplicacion;

import com.martacotera.viajes.dominio.BoardingPoint;
import com.martacotera.viajes.dominio.TripConflictException;
import com.martacotera.viajes.puertos.entrada.BoardingPointPort;
import com.martacotera.viajes.puertos.salida.BoardingPointRepositoryPort;
import java.util.List;
import java.util.UUID;
import org.springframework.transaction.annotation.Transactional;

/** Las reservas guardan el nombre del punto: cambiarlo o borrarlo no altera las que ya existen. */
@Transactional
public class BoardingPointUseCase implements BoardingPointPort {

    private final BoardingPointRepositoryPort points;

    public BoardingPointUseCase(BoardingPointRepositoryPort points) {
        this.points = points;
    }

    @Override
    @Transactional(readOnly = true)
    public List<BoardingPoint> list() {
        return points.findAll();
    }

    @Override
    public BoardingPoint create(String name, String detail) {
        return change(new BoardingPoint(UUID.randomUUID(), name, detail));
    }

    @Override
    public BoardingPoint change(BoardingPoint point) {
        boolean repeated = points.findAll().stream()
            .anyMatch(p -> !p.id().equals(point.id()) && p.name().equalsIgnoreCase(point.name()));
        if (repeated) {
            throw new TripConflictException("Ya hay un punto de recogida con ese nombre.");
        }
        points.save(point);
        return point;
    }

    @Override
    public void delete(UUID id) {
        points.delete(id);
    }
}
