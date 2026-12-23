package com.martacotera.acceso.dominio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class UserAccountTest {

    private static final Instant NOW = Instant.parse("2026-12-23T15:00:00Z");

    @Test
    void seBloqueaAlQuintoIntentoYSeLiberaSolo() {
        UserAccount user = UserAccount.admin(" Marta ", "hash");
        for (int i = 1; i < UserAccount.MAX_FAILURES; i++) {
            user.registerFailure(NOW);
        }
        assertThat(user.isLocked(NOW)).isFalse();
        user.registerFailure(NOW);
        assertThat(user.isLocked(NOW)).isTrue();
        assertThat(user.isLocked(NOW.plus(UserAccount.LOCK))).isFalse();
        assertThat(user.username()).isEqualTo("marta");
    }

    @Test
    void elAyudanteEntraConSuCorreoYDebeCambiarLaClave() {
        UserAccount user = UserAccount.assistant("Luisa", " Luisa@Correo.com ", "hash");
        assertThat(user.username()).isEqualTo("luisa@correo.com");
        assertThat(user.role()).isEqualTo(Role.ASSISTANT);
        assertThat(user.mustChangePassword()).isTrue();
        user.changePassword("otro");
        assertThat(user.mustChangePassword()).isFalse();
        assertThat(user.sessionVersion()).isEqualTo(1);
    }

    @Test
    void rechazaCorreosMalEscritos() {
        for (String email : new String[] {"", "luisa", "luisa@", "a@b.co\nBcc: x@y.co", "a@b.co,c@d.co"}) {
            assertThatThrownBy(() -> UserAccount.assistant("Luisa", email, "hash"))
                .as(email).isInstanceOf(InvalidUserException.class);
        }
    }

    @Test
    void laClaveTemporalNoSeRepite() {
        assertThat(TemporaryPassword.next()).matches("[a-z2-9]{4}-[a-z2-9]{4}-[a-z2-9]{4}")
            .isNotEqualTo(TemporaryPassword.next());
    }
}
