package com.martacotera.viajes.puertos.salida;

import com.martacotera.viajes.dominio.BoardingPoint;
import java.util.List;
import java.util.UUID;

public interface BoardingPointRepositoryPort {

    /** En el orden en que se crearon. */
    List<BoardingPoint> findAll();

    void save(BoardingPoint point);

    void delete(UUID id);
}
