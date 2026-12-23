package com.martacotera.viajes.dominio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class TripTest {

    private static final Instant NOW = Instant.parse("2026-12-23T15:00:00Z");
    private static final Duration HOLD = Duration.ofHours(12);
    private static final Passenger ANA = new Passenger("Ana", "123", "3001234567", "Terminal");

    private final Trip trip = Trip.schedule(details(40, 100_000));

    private static TripDetails details(int seats, long fare) {
        return new TripDetails(LocalDate.of(2026, 12, 27), LocalTime.of(18, 0), "", "Las Flores", seats, fare);
    }

    private static List<SeatRequest> seats(int... numbers) {
        return IntStream.of(numbers).mapToObj(n -> new SeatRequest(n, ANA)).toList();
    }

    private static List<UUID> ids(Booking booking) {
        return booking.reservations().stream().map(Reservation::id).toList();
    }

    @Test
    void reservaVariosPuestosConUnSoloCodigo() {
        Booking booking = trip.book(seats(5, 6, 7));
        assertThat(booking.reservations()).extracting(Reservation::bookingCode).containsOnly(booking.code());
        assertThat(trip.pending()).isEqualTo(300_000);
    }

    @Test
    void siUnPuestoEstaOcupadoNoReservaNinguno() {
        trip.book(seats(6));
        assertThatThrownBy(() -> trip.book(seats(5, 6))).isInstanceOf(TripConflictException.class);
        assertThatThrownBy(() -> trip.book(seats(8, 8))).isInstanceOf(TripConflictException.class);
        assertThatThrownBy(() -> trip.book(seats(41))).isInstanceOf(InvalidTripException.class);
        assertThatThrownBy(() -> trip.book(List.of())).isInstanceOf(InvalidTripException.class);
        assertThat(trip.activeReservations()).hasSize(1);
    }

    @Test
    void pagaVariosPuestosYNoCobraDosVeces() {
        Booking booking = trip.book(seats(1, 2));
        trip.pay(ids(booking), PaymentMethod.TRANSFER, "marta", NOW);
        assertThat(trip.received()).isEqualTo(200_000);
        assertThat(trip.pending()).isZero();
        assertThatThrownBy(() -> trip.pay(ids(booking), PaymentMethod.CASH, "marta", NOW))
            .isInstanceOf(TripConflictException.class);
    }

    @Test
    void anularUnPagoDejaElRegistroDeQuienLoHizo() {
        Booking booking = trip.book(seats(1));
        trip.pay(ids(booking), PaymentMethod.CASH, "ayudante", NOW);
        trip.voidPayment(ids(booking), "marta", NOW);
        assertThat(trip.received()).isZero();
        Payment payment = booking.reservations().getFirst().payments().getFirst();
        assertThat(payment.receivedBy()).isEqualTo("ayudante");
        assertThat(payment.voidedBy()).isEqualTo("marta");
    }

    @Test
    void liberarUnPuestoPagadoConservaLaPlata() {
        Booking booking = trip.book(seats(1));
        trip.pay(ids(booking), PaymentMethod.CASH, "marta", NOW);
        trip.release(ids(booking), NOW);
        trip.book(seats(1));
        assertThat(trip.received()).isZero();
        assertThat(trip.receivedFromReleased()).isEqualTo(100_000);
        assertThatThrownBy(trip::requireDeletable).isInstanceOf(TripConflictException.class);
    }

    @Test
    void laReservaDelClienteVenceSiNoPaga() {
        trip.bookAsCustomer(seats(3), HOLD, NOW);
        trip.expireHolds(NOW.plus(HOLD).minusSeconds(1));
        assertThat(trip.activeReservations()).hasSize(1);
        trip.expireHolds(NOW.plus(HOLD));
        assertThat(trip.activeReservations()).isEmpty();
    }

    @Test
    void loPagadoYLoReservadoPorElEquipoNoVence() {
        Booking customer = trip.bookAsCustomer(seats(3), HOLD, NOW);
        trip.pay(ids(customer), PaymentMethod.TRANSFER, "marta", NOW);
        trip.book(seats(4));
        trip.expireHolds(NOW.plus(Duration.ofDays(3)));
        trip.voidPayment(ids(customer), "marta", NOW);
        trip.expireHolds(NOW.plus(Duration.ofDays(3)));
        assertThat(trip.activeReservations()).hasSize(2);
    }

    @Test
    void elClienteTieneLimitesYDebeIdentificarse() {
        int[] eleven = IntStream.rangeClosed(1, 11).toArray();
        assertThatThrownBy(() -> trip.bookAsCustomer(seats(eleven), HOLD, NOW))
            .isInstanceOf(InvalidTripException.class);
        List<SeatRequest> anonymous = List.of(new SeatRequest(1, new Passenger("Ana", "", "3001234567", "")));
        assertThatThrownBy(() -> trip.bookAsCustomer(anonymous, HOLD, NOW)).isInstanceOf(InvalidTripException.class);
    }

    @Test
    void cierraALaHoraDeSalidaEnColombia() {
        assertThat(trip.isOpen(Instant.parse("2026-12-27T22:59:00Z"))).isTrue();
        assertThat(trip.isOpen(Instant.parse("2026-12-27T23:00:00Z"))).isFalse();
        assertThatThrownBy(() -> trip.bookAsCustomer(seats(1), HOLD, Instant.parse("2026-12-28T00:00:00Z")))
            .isInstanceOf(TripConflictException.class);
    }

    @Test
    void cambiarElPrecioRespetaAQuienYaReservo() {
        trip.book(seats(1));
        trip.changeDetails(details(40, 150_000));
        trip.book(seats(2));
        assertThat(trip.pending()).isEqualTo(250_000);
    }

    @Test
    void noSePuedeAchicarElBusPorDebajoDeUnPuestoVendido() {
        trip.book(seats(40));
        assertThatThrownBy(() -> trip.changeDetails(details(30, 100_000))).isInstanceOf(TripConflictException.class);
    }
}
