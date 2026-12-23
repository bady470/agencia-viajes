package com.martacotera.viajes.infraestructura.salida.persistencia;

import com.martacotera.viajes.dominio.Passenger;
import com.martacotera.viajes.dominio.Payment;
import com.martacotera.viajes.dominio.PaymentMethod;
import com.martacotera.viajes.dominio.Reservation;
import com.martacotera.viajes.dominio.Trip;
import com.martacotera.viajes.dominio.TripDetails;
import com.martacotera.viajes.puertos.salida.TripRepositoryPort;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;

public class JdbcTripRepositoryAdapter implements TripRepositoryPort {

    private static final String TRIPS =
        "SELECT id, fecha, hora, origen, destino, puestos, precio FROM viajes.tbl_viajes";

    private final JdbcClient jdbc;

    public JdbcTripRepositoryAdapter(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Trip> findAll() {
        return withReservations(jdbc.sql(TRIPS + " ORDER BY fecha, hora NULLS LAST, id").query(this::trip).list(), null);
    }

    @Override
    public Optional<Trip> findById(UUID id) {
        return find(id, "");
    }

    @Override
    public Optional<Trip> findByIdForUpdate(UUID id) {
        return find(id, " FOR UPDATE");
    }

    private Optional<Trip> find(UUID id, String lock) {
        List<Trip> found = jdbc.sql(TRIPS + " WHERE id = :id" + lock).param("id", id).query(this::trip).list();
        return withReservations(found, id).stream().findFirst();
    }

    /** Tres consultas en total, sin importar cuantos viajes haya. */
    private List<Trip> withReservations(List<Trip> trips, UUID tripId) {
        if (trips.isEmpty()) {
            return trips;
        }
        Map<UUID, List<Payment>> payments = new HashMap<>();
        jdbc.sql("""
                SELECT p.id, p.reserva_id, p.medio, p.pagado_en, p.recibido_por, p.anulado_en, p.anulado_por
                  FROM viajes.tbl_pagos p JOIN viajes.tbl_reservas r ON r.id = p.reserva_id
                 WHERE CAST(:tripId AS uuid) IS NULL OR r.viaje_id = :tripId
                 ORDER BY p.pagado_en""")
            .param("tripId", tripId, java.sql.Types.OTHER)
            .query(rs -> {
                payments.computeIfAbsent(rs.getObject("reserva_id", UUID.class), k -> new ArrayList<>())
                    .add(new Payment(rs.getObject("id", UUID.class), PaymentMethod.valueOf(rs.getString("medio")),
                        instant(rs, "pagado_en"), rs.getString("recibido_por"), instant(rs, "anulado_en"),
                        rs.getString("anulado_por")));
            });
        Map<UUID, List<Reservation>> reservations = new HashMap<>();
        jdbc.sql("""
                SELECT id, viaje_id, codigo, puesto, precio, nombre, documento, telefono, sube_en, vence_en,
                       cancelada_en
                  FROM viajes.tbl_reservas
                 WHERE CAST(:tripId AS uuid) IS NULL OR viaje_id = :tripId
                 ORDER BY puesto""")
            .param("tripId", tripId, java.sql.Types.OTHER)
            .query(rs -> {
                UUID id = rs.getObject("id", UUID.class);
                Passenger passenger = new Passenger(rs.getString("nombre"), rs.getString("documento"),
                    rs.getString("telefono"), rs.getString("sube_en"));
                reservations.computeIfAbsent(rs.getObject("viaje_id", UUID.class), k -> new ArrayList<>())
                    .add(new Reservation(id, rs.getString("codigo"), rs.getInt("puesto"), rs.getLong("precio"), passenger,
                        instant(rs, "vence_en"), instant(rs, "cancelada_en"), payments.getOrDefault(id, List.of())));
            });
        return trips.stream()
            .map(t -> new Trip(t.id(), t.details(), reservations.getOrDefault(t.id(), List.of()))).toList();
    }

    @Override
    public Optional<UUID> findIdByBookingCode(String code) {
        return jdbc.sql("SELECT DISTINCT viaje_id FROM viajes.tbl_reservas WHERE codigo = :code").param("code", code)
            .query(UUID.class).optional();
    }

    @Override
    public void save(Trip trip) {
        TripDetails d = trip.details();
        jdbc.sql("""
                INSERT INTO viajes.tbl_viajes (id, fecha, hora, origen, destino, puestos, precio)
                VALUES (:id, :date, :time, :origin, :destination, :seats, :fare)
                ON CONFLICT (id) DO UPDATE SET fecha = excluded.fecha, hora = excluded.hora, origen = excluded.origen,
                    destino = excluded.destino, puestos = excluded.puestos, precio = excluded.precio""")
            .param("id", trip.id()).param("date", d.date()).param("time", d.time(), java.sql.Types.TIME)
            .param("origin", d.origin()).param("destination", d.destination())
            .param("seats", d.seatCount()).param("fare", d.fare())
            .update();
        // Las canceladas primero: asi el indice unico del puesto ya esta libre si se volvio a vender.
        trip.reservations().stream().filter(r -> !r.isActive()).forEach(r -> save(trip.id(), r));
        trip.activeReservations().forEach(r -> save(trip.id(), r));
    }

    private void save(UUID tripId, Reservation r) {
        Passenger p = r.passenger();
        jdbc.sql("""
                INSERT INTO viajes.tbl_reservas
                    (id, viaje_id, codigo, puesto, precio, nombre, documento, telefono, sube_en, vence_en, cancelada_en)
                VALUES (:id, :tripId, :code, :seat, :fare, :name, :document, :phone, :boarding, :expiresAt,
                    :cancelledAt)
                ON CONFLICT (id) DO UPDATE SET nombre = excluded.nombre, documento = excluded.documento,
                    telefono = excluded.telefono, sube_en = excluded.sube_en, vence_en = excluded.vence_en,
                    cancelada_en = excluded.cancelada_en""")
            .param("id", r.id()).param("tripId", tripId).param("code", r.bookingCode()).param("seat", r.seat()).param("fare", r.fare())
            .param("name", p.name()).param("document", p.document()).param("phone", p.phone())
            .param("boarding", p.boardingPoint())
            .param("expiresAt", timestamp(r.expiresAt()), java.sql.Types.TIMESTAMP_WITH_TIMEZONE)
            .param("cancelledAt", timestamp(r.cancelledAt()), java.sql.Types.TIMESTAMP_WITH_TIMEZONE)
            .update();
        for (Payment payment : r.payments()) {
            jdbc.sql("""
                    INSERT INTO viajes.tbl_pagos (id, reserva_id, medio, pagado_en, recibido_por, anulado_en, anulado_por)
                    VALUES (:id, :reservationId, :method, :paidAt, :receivedBy, :voidedAt, :voidedBy)
                    ON CONFLICT (id) DO UPDATE SET anulado_en = excluded.anulado_en,
                        anulado_por = excluded.anulado_por""")
                .param("id", payment.id()).param("reservationId", r.id()).param("method", payment.method().name())
                .param("paidAt", timestamp(payment.paidAt())).param("receivedBy", payment.receivedBy())
                .param("voidedAt", timestamp(payment.voidedAt()), java.sql.Types.TIMESTAMP_WITH_TIMEZONE)
                .param("voidedBy", payment.voidedBy(), java.sql.Types.VARCHAR)
                .update();
        }
    }

    @Override
    public void delete(UUID id) {
        jdbc.sql("DELETE FROM viajes.tbl_viajes WHERE id = :id").param("id", id).update();
    }

    private Trip trip(ResultSet rs, int row) throws SQLException {
        TripDetails details = new TripDetails(rs.getObject("fecha", LocalDate.class),
            rs.getObject("hora", LocalTime.class), rs.getString("origen"), rs.getString("destino"),
            rs.getInt("puestos"), rs.getLong("precio"));
        return new Trip(rs.getObject("id", UUID.class), details, List.of());
    }

    private static Instant instant(ResultSet rs, String column) throws SQLException {
        OffsetDateTime value = rs.getObject(column, OffsetDateTime.class);
        return value == null ? null : value.toInstant();
    }

    private static OffsetDateTime timestamp(Instant value) {
        return value == null ? null : value.atOffset(ZoneOffset.UTC);
    }
}
