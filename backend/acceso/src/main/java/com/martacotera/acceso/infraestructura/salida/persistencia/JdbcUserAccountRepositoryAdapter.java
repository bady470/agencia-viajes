package com.martacotera.acceso.infraestructura.salida.persistencia;

import com.martacotera.acceso.dominio.Role;
import com.martacotera.acceso.dominio.UserAccount;
import com.martacotera.acceso.puertos.salida.UserAccountRepositoryPort;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;

public class JdbcUserAccountRepositoryAdapter implements UserAccountRepositoryPort {

    private static final String USERS = """
        SELECT id, usuario, nombre, correo, rol, clave_hash, debe_cambiar_clave, activo, version_sesion,
               intentos_fallidos, bloqueado_hasta
          FROM acceso.tbl_usuarios""";

    private final JdbcClient jdbc;

    public JdbcUserAccountRepositoryAdapter(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<UserAccount> findAll() {
        return jdbc.sql(USERS + " ORDER BY creado_en, id").query(JdbcUserAccountRepositoryAdapter::user).list();
    }

    @Override
    public Optional<UserAccount> findById(UUID id) {
        return jdbc.sql(USERS + " WHERE id = :id").param("id", id)
            .query(JdbcUserAccountRepositoryAdapter::user).optional();
    }

    @Override
    public Optional<UserAccount> findByIdForUpdate(UUID id) {
        return jdbc.sql(USERS + " WHERE id = :id FOR UPDATE").param("id", id)
            .query(JdbcUserAccountRepositoryAdapter::user).optional();
    }

    @Override
    public Optional<UserAccount> findByUsernameForUpdate(String username) {
        return jdbc.sql(USERS + " WHERE usuario = :username FOR UPDATE").param("username", username)
            .query(JdbcUserAccountRepositoryAdapter::user).optional();
    }

    @Override
    public void save(UserAccount user) {
        OffsetDateTime locked = user.lockedUntil() == null ? null : user.lockedUntil().atOffset(ZoneOffset.UTC);
        jdbc.sql("""
                INSERT INTO acceso.tbl_usuarios (id, usuario, nombre, correo, rol, clave_hash, debe_cambiar_clave,
                    activo, version_sesion, intentos_fallidos, bloqueado_hasta)
                VALUES (:id, :username, :name, :email, :role, :hash, :mustChange, :active, :version, :failures, :locked)
                ON CONFLICT (id) DO UPDATE SET clave_hash = excluded.clave_hash,
                    debe_cambiar_clave = excluded.debe_cambiar_clave, activo = excluded.activo,
                    version_sesion = excluded.version_sesion, intentos_fallidos = excluded.intentos_fallidos,
                    bloqueado_hasta = excluded.bloqueado_hasta""")
            .param("id", user.id()).param("username", user.username()).param("name", user.name())
            .param("email", user.email(), Types.VARCHAR).param("role", user.role().name())
            .param("hash", user.passwordHash()).param("mustChange", user.mustChangePassword())
            .param("active", user.isActive()).param("version", user.sessionVersion())
            .param("failures", user.failures()).param("locked", locked, Types.TIMESTAMP_WITH_TIMEZONE)
            .update();
    }

    private static UserAccount user(ResultSet rs, int row) throws SQLException {
        OffsetDateTime locked = rs.getObject("bloqueado_hasta", OffsetDateTime.class);
        return new UserAccount(rs.getObject("id", UUID.class), rs.getString("usuario"), rs.getString("nombre"),
            rs.getString("correo"), Role.valueOf(rs.getString("rol")), rs.getString("clave_hash"),
            rs.getBoolean("debe_cambiar_clave"), rs.getBoolean("activo"), rs.getInt("version_sesion"),
            rs.getInt("intentos_fallidos"), locked == null ? null : locked.toInstant());
    }
}
