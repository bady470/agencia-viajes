package com.martacotera.encomiendas.infraestructura.salida.persistencia;

import com.martacotera.encomiendas.dominio.Contact;
import com.martacotera.encomiendas.dominio.Parcel;
import com.martacotera.encomiendas.dominio.ParcelDetails;
import com.martacotera.encomiendas.dominio.ParcelStatus;
import com.martacotera.encomiendas.puertos.salida.ParcelRepositoryPort;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;

public class JdbcParcelRepositoryAdapter implements ParcelRepositoryPort {

    private final JdbcClient jdbc;

    public JdbcParcelRepositoryAdapter(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public long nextNumber() {
        return jdbc.sql("SELECT nextval('encomiendas.seq_guias')").query(Long.class).single();
    }

    @Override
    public List<Parcel> findAll() {
        return jdbc.sql("SELECT * FROM encomiendas.tbl_encomiendas ORDER BY registrada_en DESC, id")
            .query(JdbcParcelRepositoryAdapter::parcel).list();
    }

    @Override
    public Optional<Parcel> findByIdForUpdate(UUID id) {
        return jdbc.sql("SELECT * FROM encomiendas.tbl_encomiendas WHERE id = :id FOR UPDATE").param("id", id)
            .query(JdbcParcelRepositoryAdapter::parcel).optional();
    }

    @Override
    public Optional<Parcel> findByTrackingCode(String code) {
        return jdbc.sql("SELECT * FROM encomiendas.tbl_encomiendas WHERE guia = :code").param("code", code)
            .query(JdbcParcelRepositoryAdapter::parcel).optional();
    }

    @Override
    public void save(Parcel parcel) {
        ParcelDetails d = parcel.details();
        jdbc.sql("""
                INSERT INTO encomiendas.tbl_encomiendas
                    (id, guia, registrada_en, envia_nombre, envia_telefono, recibe_nombre, recibe_telefono, destino,
                     fecha_camion, descripcion, peso_kg, valor, estado, pagada_en, pagada_a, entregada_en)
                VALUES (:id, :code, :registeredAt, :senderName, :senderPhone, :recipientName, :recipientPhone,
                    :destination, :departure, :description, :weight, :price, :status, :paidAt, :paidTo,
                    :deliveredAt)
                ON CONFLICT (id) DO UPDATE SET envia_nombre = excluded.envia_nombre,
                    envia_telefono = excluded.envia_telefono, recibe_nombre = excluded.recibe_nombre,
                    recibe_telefono = excluded.recibe_telefono, destino = excluded.destino,
                    fecha_camion = excluded.fecha_camion, descripcion = excluded.descripcion,
                    peso_kg = excluded.peso_kg, valor = excluded.valor, estado = excluded.estado,
                    pagada_en = excluded.pagada_en, pagada_a = excluded.pagada_a,
                    entregada_en = excluded.entregada_en""")
            .param("id", parcel.id()).param("code", parcel.trackingCode())
            .param("registeredAt", timestamp(parcel.registeredAt()))
            .param("senderName", d.sender().name()).param("senderPhone", d.sender().phone())
            .param("recipientName", d.recipient().name()).param("recipientPhone", d.recipient().phone())
            .param("destination", d.destination()).param("departure", d.departureDate())
            .param("description", d.description()).param("weight", d.weightKg(), Types.NUMERIC)
            .param("price", d.price()).param("status", parcel.status().name())
            .param("paidAt", timestamp(parcel.paidAt()), Types.TIMESTAMP_WITH_TIMEZONE)
            .param("paidTo", parcel.paidTo(), Types.VARCHAR)
            .param("deliveredAt", timestamp(parcel.deliveredAt()), Types.TIMESTAMP_WITH_TIMEZONE)
            .update();
    }

    private static Parcel parcel(ResultSet rs, int row) throws SQLException {
        ParcelDetails details = new ParcelDetails(
            new Contact(rs.getString("envia_nombre"), rs.getString("envia_telefono")),
            new Contact(rs.getString("recibe_nombre"), rs.getString("recibe_telefono")),
            rs.getString("destino"), rs.getObject("fecha_camion", LocalDate.class), rs.getString("descripcion"),
            rs.getBigDecimal("peso_kg"), rs.getLong("valor"));
        return new Parcel(rs.getObject("id", UUID.class), rs.getString("guia"), instant(rs, "registrada_en"), details,
            ParcelStatus.valueOf(rs.getString("estado")), instant(rs, "pagada_en"), rs.getString("pagada_a"),
            instant(rs, "entregada_en"));
    }

    private static Instant instant(ResultSet rs, String column) throws SQLException {
        OffsetDateTime value = rs.getObject(column, OffsetDateTime.class);
        return value == null ? null : value.toInstant();
    }

    private static OffsetDateTime timestamp(Instant value) {
        return value == null ? null : value.atOffset(ZoneOffset.UTC);
    }
}
