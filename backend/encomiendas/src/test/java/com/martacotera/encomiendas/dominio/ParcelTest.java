package com.martacotera.encomiendas.dominio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ParcelTest {

    private static final Instant NOW = Instant.parse("2026-12-23T15:00:00Z");

    private static ParcelDetails details(long price) {
        return new ParcelDetails(new Contact("Ana", ""), new Contact("Luis", ""), "Las Flores, Sucre",
            LocalDate.of(2027, 2, 20), "Nevera", null, price);
    }

    @Test
    void numeraLaGuia() {
        assertThat(Parcel.register(7, details(1), false, "marta", NOW).trackingCode()).isEqualTo("MC-0007");
        assertThat(Parcel.register(12345, details(1), false, "marta", NOW).trackingCode()).isEqualTo("MC-12345");
    }

    @Test
    void avanzaPasoAPasoYSePuedeCorregir() {
        Parcel parcel = Parcel.register(1, details(1), false, "marta", NOW);
        assertThatThrownBy(() -> parcel.changeStatus(ParcelStatus.DELIVERED, NOW))
            .isInstanceOf(ParcelConflictException.class);
        parcel.changeStatus(ParcelStatus.IN_TRANSIT, NOW);
        parcel.changeStatus(ParcelStatus.DELIVERED, NOW);
        assertThat(parcel.deliveredAt()).isEqualTo(NOW);
        parcel.changeStatus(ParcelStatus.IN_TRANSIT, NOW);
        assertThat(parcel.deliveredAt()).isNull();
    }

    @Test
    void pagadaNoCambiaDeValor() {
        Parcel parcel = Parcel.register(1, details(50_000), true, "marta", NOW);
        assertThatThrownBy(() -> parcel.changeDetails(details(60_000))).isInstanceOf(ParcelConflictException.class);
        parcel.changePaid(false, "marta", NOW);
        parcel.changeDetails(details(60_000));
        assertThat(parcel.details().price()).isEqualTo(60_000);
    }

    @Test
    void exigeQuienEnviaYValor() {
        assertThatThrownBy(() -> new Contact(" ", "300")).isInstanceOf(InvalidParcelException.class);
        assertThatThrownBy(() -> details(0)).isInstanceOf(InvalidParcelException.class);
    }
}
