package com.martacotera.acceso.dominio;

import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

/** Quien entra al panel. La clave solo se conoce cifrada. */
public final class UserAccount {

    static final int MAX_FAILURES = 5;
    static final Duration LOCK = Duration.ofMinutes(15);

    private final UUID id;
    private final String username;
    private final String name;
    /** Nulo solo en el primer administrador, que se crea desde la configuracion. */
    private final String email;
    private final Role role;
    private String passwordHash;
    private boolean mustChangePassword;
    private boolean active;
    /** Cambia con la clave o al desactivar: las sesiones abiertas con la version anterior dejan de servir. */
    private int sessionVersion;
    private int failures;
    private Instant lockedUntil;

    public UserAccount(UUID id, String username, String name, String email, Role role, String passwordHash,
                       boolean mustChangePassword, boolean active, int sessionVersion, int failures,
                       Instant lockedUntil) {
        this.id = id;
        this.username = username;
        this.name = name;
        this.email = email;
        this.role = role;
        this.passwordHash = passwordHash;
        this.mustChangePassword = mustChangePassword;
        this.active = active;
        this.sessionVersion = sessionVersion;
        this.failures = failures;
        this.lockedUntil = lockedUntil;
    }

    public static UserAccount admin(String username, String passwordHash) {
        return new UserAccount(UUID.randomUUID(), normalize(username), username.strip(), null, Role.ADMIN,
            passwordHash, false, true, 0, 0, null);
    }

    /** Entra con su correo y una clave temporal. */
    public static UserAccount assistant(String name, String email, String passwordHash) {
        String cleanName = name == null ? "" : name.strip();
        String cleanEmail = normalize(email);
        if (cleanName.isEmpty() || cleanName.length() > 120) {
            throw new InvalidUserException("Escribe el nombre de la persona.");
        }
        if (cleanEmail.length() > 120 || !cleanEmail.matches("[^\\s@,;<>]+@[^\\s@,;<>]+\\.[^\\s@,;<>]+")) {
            throw new InvalidUserException("Escribe un correo válido.");
        }
        return new UserAccount(UUID.randomUUID(), cleanEmail, cleanName, cleanEmail, Role.ASSISTANT, passwordHash,
            true, true, 0, 0, null);
    }

    /** En el celular el teclado pone mayuscula al inicio: "Marta" y "marta" son el mismo usuario. */
    public static String normalize(String username) {
        return username == null ? "" : username.strip().toLowerCase(Locale.ROOT);
    }

    public boolean isLocked(Instant now) {
        return lockedUntil != null && now.isBefore(lockedUntil);
    }

    public void registerFailure(Instant now) {
        failures++;
        if (failures >= MAX_FAILURES) {
            failures = 0;
            lockedUntil = now.plus(LOCK);
        }
    }

    public void registerSuccess() {
        failures = 0;
        lockedUntil = null;
    }

    public void changePassword(String hash) {
        passwordHash = hash;
        mustChangePassword = false;
        sessionVersion++;
    }

    public void resetPassword(String hash) {
        passwordHash = hash;
        mustChangePassword = true;
        sessionVersion++;
        registerSuccess();
    }

    public void changeActive(boolean value) {
        active = value;
        sessionVersion++;
    }

    public UUID id() {
        return id;
    }

    public String username() {
        return username;
    }

    public String name() {
        return name;
    }

    public String email() {
        return email;
    }

    public Role role() {
        return role;
    }

    public String passwordHash() {
        return passwordHash;
    }

    public boolean mustChangePassword() {
        return mustChangePassword;
    }

    public boolean isActive() {
        return active;
    }

    public int sessionVersion() {
        return sessionVersion;
    }

    public int failures() {
        return failures;
    }

    public Instant lockedUntil() {
        return lockedUntil;
    }
}
