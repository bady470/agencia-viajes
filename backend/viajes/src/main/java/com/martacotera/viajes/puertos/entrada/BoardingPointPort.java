package com.martacotera.viajes.puertos.entrada;

import com.martacotera.viajes.dominio.BoardingPoint;
import java.util.List;
import java.util.UUID;

/** Los puntos de recogida que ofrece el negocio. */
public interface BoardingPointPort {

    List<BoardingPoint> list();

    BoardingPoint create(String name, String detail);

    BoardingPoint change(BoardingPoint point);

    void delete(UUID id);
}
