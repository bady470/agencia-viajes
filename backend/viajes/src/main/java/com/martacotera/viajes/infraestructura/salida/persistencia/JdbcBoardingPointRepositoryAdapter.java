package com.martacotera.viajes.infraestructura.salida.persistencia;

import com.martacotera.viajes.dominio.BoardingPoint;
import com.martacotera.viajes.puertos.salida.BoardingPointRepositoryPort;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;

public class JdbcBoardingPointRepositoryAdapter implements BoardingPointRepositoryPort {

    private final JdbcClient jdbc;

    public JdbcBoardingPointRepositoryAdapter(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<BoardingPoint> findAll() {
        return jdbc.sql("SELECT id, nombre, detalle FROM viajes.tbl_puntos_recogida ORDER BY creado_en, id")
            .query((rs, row) -> new BoardingPoint(rs.getObject("id", UUID.class), rs.getString("nombre"),
                rs.getString("detalle"))).list();
    }

    @Override
    public void save(BoardingPoint point) {
        jdbc.sql("""
                INSERT INTO viajes.tbl_puntos_recogida (id, nombre, detalle) VALUES (:id, :name, :detail)
                ON CONFLICT (id) DO UPDATE SET nombre = excluded.nombre, detalle = excluded.detalle""")
            .param("id", point.id()).param("name", point.name()).param("detail", point.detail()).update();
    }

    @Override
    public void delete(UUID id) {
        jdbc.sql("DELETE FROM viajes.tbl_puntos_recogida WHERE id = :id").param("id", id).update();
    }
}
