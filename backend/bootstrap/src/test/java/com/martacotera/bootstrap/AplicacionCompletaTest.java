package com.martacotera.bootstrap;

import static org.assertj.core.api.Assertions.assertThat;

import com.icegreen.greenmail.util.GreenMail;
import com.icegreen.greenmail.util.ServerSetup;
import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import jakarta.mail.internet.MimeMessage;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/** La aplicacion entera por HTTP contra un PostgreSQL real, con sus migraciones. */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class AplicacionCompletaTest {

    private static final String PASSWORD = "clave-de-prueba";
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final GreenMail mail = new GreenMail(new ServerSetup(3925, "localhost", ServerSetup.PROTOCOL_SMTP));
    private static EmbeddedPostgres postgres;

    @Value("${local.server.port}")
    private int port;
    private final HttpClient http = HttpClient.newHttpClient();
    private String token;

    record Answer(int status, JsonNode body) {
    }

    @BeforeAll
    static void startPostgres() throws Exception {
        postgres();
        mail.start();
    }

    @AfterAll
    static void stopPostgres() throws Exception {
        mail.stop();
        postgres.close();
    }

    private static synchronized EmbeddedPostgres postgres() throws Exception {
        if (postgres == null) {
            postgres = EmbeddedPostgres.builder()
                .setLocaleConfig("encoding", "UTF8").setLocaleConfig("locale", "C").start();
        }
        return postgres;
    }

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) throws Exception {
        String url = postgres().getJdbcUrl("postgres", "postgres");
        registry.add("DB_URL", () -> url);
        registry.add("DB_USERNAME", () -> "postgres");
        registry.add("DB_PASSWORD", () -> "postgres");
        registry.add("JWT_SECRET", () -> "MDEyMzQ1Njc4OTAxMjM0NTY3ODkwMTIzNDU2Nzg5MDE=");
        registry.add("MAIL_PORT", () -> "3925");
        registry.add("MAIL_TLS", () -> "false");
        registry.add("MAIL_FROM", () -> "viajes@correo.test");
        registry.add("ADMIN_USERNAME", () -> "marta");
        registry.add("ADMIN_PASSWORD", () -> PASSWORD);
    }

    @Test
    void entregaLaPaginaEnLasRutasDeAngular() throws Exception {
        for (String path : List.of("/", "/panel", "/panel/viajes/1", "/viaje/1", "/reserva/VM-ABCD2345")) {
            HttpResponse<String> page = page(path);
            assertThat(page.statusCode()).as(path).isEqualTo(200);
            assertThat(page.body()).as(path).contains("Pagina de prueba");
        }
        assertThat(page("/prueba.js").headers().firstValue("Cache-Control").orElse("")).contains("immutable");
        assertThat(page("/api/v1/no-existe").statusCode()).isEqualTo(401);
        assertThat(page("/api/otra").statusCode()).isEqualTo(401);
    }

    private HttpResponse<String> page(String path) throws Exception {
        return http.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).build(),
            HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void sinSesionSoloSeVeLoPublico() throws Exception {
        for (String path : List.of("/trips", "/parcels", "/users", "/trips/accounts", "/boarding-points")) {
            assertThat(call("GET", path, null).status()).as(path).isEqualTo(401);
        }
        assertThat(call("GET", "/public/trips", null).status()).isEqualTo(200);
        assertThat(call("GET", "/public/payment-info", null).body().at("/whatsapp").asString()).isEqualTo("3225252670");
        token = "no.es.valido";
        assertThat(call("GET", "/trips", null).status()).isEqualTo(401);
    }

    @Test
    void elEquipoReservaVariosPuestosLosCobraYLosLibera() throws Exception {
        login();
        String trip = "/trips/" + newTrip();
        Answer booked = call("POST", trip + "/reservations", seats("", 5, 6));
        assertThat(booked.status()).isEqualTo(201);
        assertThat(booked.body().at("/reservations/1/name").asString()).isEqualTo("José Peña");
        assertThat(call("POST", trip + "/reservations", seats("", 6, 7)).status()).isEqualTo(409);

        String ids = "{\"reservationIds\":[\"" + booked.body().at("/reservations/0/id").asString() + "\",\""
            + booked.body().at("/reservations/1/id").asString() + "\"],\"method\":\"TRANSFER\"}";
        Answer paid = call("POST", trip + "/payments", ids);
        assertThat(paid.body().at("/trip/seatsPaid").asInt()).isEqualTo(2);
        assertThat(paid.body().at("/reservations/0/payment/receivedBy").asString()).isEqualTo("marta");
        assertThat(call("POST", trip + "/payments", ids).status()).isEqualTo(409);
        assertThat(call("GET", "/trips/payments", null).body().at("/0/amount").asLong()).isEqualTo(100_000);
        assertThat(call("POST", trip + "/voided-payments", ids).body().at("/trip/seatsPaid").asInt()).isZero();
        assertThat(call("POST", trip + "/payments", ids).status()).isEqualTo(200);
        assertThat(call("POST", trip + "/released-seats", ids).body().at("/trip/seatsSold").asInt()).isZero();
        assertThat(call("POST", trip + "/reservations", seats("", 5)).status()).isEqualTo(201);
        assertThat(call("GET", "/trips/accounts", null).body().toString()).contains("\"receivedFromReleased\":200000");
        assertThat(call("DELETE", trip, null).status()).isEqualTo(409);
    }

    @Test
    void unClienteReservaVariosPuestosSinCuenta() throws Exception {
        login();
        String id = newTrip();
        Answer point = call("POST", "/boarding-points", "{\"name\":\"Terminal\",\"detail\":\"Puerta 3\"}");
        assertThat(call("POST", "/boarding-points", "{\"name\":\"terminal\"}").status()).isEqualTo(409);
        String admin = token;
        token = null;

        String path = "/public/trips/" + id + "/bookings";
        assertThat(call("GET", "/public/boarding-points", null).body().at("/0/name").asString()).isEqualTo("Terminal");
        assertThat(call("POST", path, seats("Otro lado", 1)).status()).isEqualTo(422);
        Answer booked = call("POST", path, seats("Terminal", 10, 11));
        assertThat(booked.status()).isEqualTo(201);
        assertThat(booked.body().at("/total").asLong()).isEqualTo(200_000);
        assertThat(booked.body().at("/status").asString()).isEqualTo("PENDING");

        Answer trip = call("GET", "/public/trips/" + id, null);
        assertThat(trip.body().at("/takenSeats").toString()).isEqualTo("[10,11]");
        String code = booked.body().at("/code").asString();
        Answer found = call("GET", "/public/bookings/" + code.toLowerCase(), null);
        assertThat(found.status()).isEqualTo(200);
        assertThat(trip.body().toString() + found.body()).doesNotContain("José", "3001234567", "1002003");
        assertThat(call("GET", "/public/bookings/VM-NOEXISTE", null).status()).isEqualTo(404);

        token = admin;
        Answer panel = call("GET", "/trips/" + id, null);
        assertThat(panel.body().at("/reservations/0/bookingCode").asString()).isEqualTo(code);
        JsonNode pending = null;
        for (JsonNode booking : call("GET", "/trips/pending-bookings", null).body()) {
            pending = booking.at("/code").asString().equals(code) ? booking : pending;
        }
        assertThat(pending).isNotNull();
        assertThat(pending.at("/seats").toString()).isEqualTo("[10,11]");
        assertThat(pending.at("/total").asLong()).isEqualTo(200_000);
        call("DELETE", "/boarding-points/" + point.body().at("/id").asString(), null);
    }

    @Test
    void elClienteRecibeSuReservaPorCorreo() throws Exception {
        login();
        String path = "/public/trips/" + newTrip() + "/bookings";
        token = null;
        assertThat(call("GET", "/public/booking-options", null).body().at("/email").asBoolean()).isTrue();
        String body = seats("", 20, 21);
        assertThat(call("POST", path, withEmail(body, "malo")).status()).isEqualTo(422);
        Answer booked = call("POST", path, withEmail(body, "ana@cliente.test"));
        assertThat(booked.status()).isEqualTo(201);

        MimeMessage[] received = {};
        for (int i = 0; i < 50 && received.length == 0; i++) {
            Thread.sleep(100);
            received = mail.getReceivedMessagesForDomain("ana@cliente.test");
        }
        assertThat(received).hasSize(1);
        String code = booked.body().at("/code").asString();
        assertThat(received[0].getSubject()).contains(code);
        assertThat((String) received[0].getContent()).contains("Puestos: 20, 21", "$200.000", "27 de diciembre",
            "/reserva/" + code).doesNotContain("José", "1002003");
    }

    @Test
    void siElCorreoDelClienteFallaLaReservaQueda() throws Exception {
        login();
        String path = "/public/trips/" + newTrip() + "/bookings";
        mail.stop();
        try {
            Answer booked = call("POST", path, withEmail(seats("", 1), "ana@cliente.test"));
            assertThat(booked.status()).isEqualTo(201);
            assertThat(call("GET", "/public/bookings/" + booked.body().at("/code").asString(), null).status())
                .isEqualTo(200);
        } finally {
            mail.start();
        }
    }

    private static String withEmail(String seats, String email) {
        return seats.substring(0, seats.length() - 1) + ",\"email\":\"" + email + "\"}";
    }

    @Test
    void dosPersonasNoCompranElMismoPuesto() throws Exception {
        login();
        String path = "/public/trips/" + newTrip() + "/bookings";
        Callable<Integer> buy = () -> call("POST", path, seats("", 9)).status();
        try (var pool = Executors.newFixedThreadPool(8)) {
            List<Integer> results = new java.util.ArrayList<>();
            for (Future<Integer> f : pool.invokeAll(Collections.nCopies(8, buy))) {
                results.add(f.get());
            }
            assertThat(results).containsOnlyOnce(201);
            assertThat(results.stream().filter(s -> s == 409)).hasSize(7);
        }
    }

    @Test
    void elAyudanteRecibeSuClavePorCorreoYTieneMenosPermisos() throws Exception {
        login();
        String trip = "/trips/" + newTrip();
        String reservation = call("POST", trip + "/reservations", seats("", 1)).body()
            .at("/reservations/0/id").asString();
        String ids = "{\"reservationIds\":[\"" + reservation + "\"],\"method\":\"CASH\"}";
        Answer created = call("POST", "/users", "{\"name\":\"Luisa Ñáñez\",\"email\":\"Luisa@correo.test\"}");
        assertThat(created.status()).isEqualTo(201);
        assertThat(call("POST", "/users", "{\"name\":\"Otra\",\"email\":\"luisa@correo.test\"}").status())
            .isEqualTo(409);
        String user = "/users/" + created.body().at("/id").asString();
        String admin = token;
        String temporary = passwordFromLastMail("luisa@correo.test");

        // Con la clave temporal no puede hacer nada mas que cambiarla
        assertThat(login("luisa@correo.test", temporary).at("/mustChangePassword").asBoolean()).isTrue();
        assertThat(call("GET", "/trips", null).status()).isEqualTo(403);
        assertThat(changePassword("mala", "clave-de-luisa").status()).isEqualTo(422);
        assertThat(changePassword(temporary, "corta").status()).isEqualTo(422);
        String old = token;
        Answer changed = changePassword(temporary, "clave-de-luisa");
        assertThat(changed.status()).isEqualTo(200);
        assertThat(call("GET", "/trips", null).status()).as("la sesion vieja se cierra").isEqualTo(401);

        token = changed.body().at("/token").asString();
        assertThat(token).isNotEqualTo(old);
        assertThat(call("GET", trip, null).status()).isEqualTo(200);
        assertThat(call("POST", trip + "/payments", ids).body().at("/reservations/0/payment/receivedBy").asString())
            .isEqualTo("Luisa Ñáñez");
        assertThat(call("GET", "/parcels", null).status()).isEqualTo(200);
        assertThat(call("GET", "/users", null).status()).isEqualTo(403);
        assertThat(call("GET", "/trips/accounts", null).status()).isEqualTo(403);
        assertThat(call("GET", "/trips/payments", null).status()).isEqualTo(403);
        assertThat(call("GET", "/trips/pending-bookings", null).status()).isEqualTo(200);
        assertThat(call("POST", "/trips", "{}").status()).isEqualTo(403);
        assertThat(call("PUT", trip, "{}").status()).isEqualTo(403);
        assertThat(call("DELETE", trip, null).status()).isEqualTo(403);
        assertThat(call("POST", trip + "/voided-payments", ids).status()).isEqualTo(403);
        assertThat(call("POST", trip + "/released-seats", ids).status()).isEqualTo(403);
        assertThat(call("POST", "/boarding-points", "{}").status()).isEqualTo(403);
        assertThat(call("PUT", "/payment-info", "{}").status()).isEqualTo(403);
        assertThat(call("DELETE", "/parcels/" + java.util.UUID.randomUUID() + "/payment", null).status()).isEqualTo(403);

        // Al desactivarla sale de inmediato
        String luisa = token;
        token = admin;
        assertThat(call("PUT", user + "/active", "{\"active\":false}").status()).isEqualTo(200);
        token = luisa;
        assertThat(call("GET", "/trips", null).status()).isEqualTo(401);
        token = admin;
        call("PUT", user + "/active", "{\"active\":true}");
        assertThat(call("POST", user + "/password-reset", null).status()).isEqualTo(200);
        assertThat(passwordFromLastMail("luisa@correo.test")).isNotEqualTo(temporary);
    }

    @Test
    void siElCorreoNoSaleElUsuarioNoSeCrea() throws Exception {
        login();
        mail.stop();
        try {
            Answer failed = call("POST", "/users", "{\"name\":\"Pedro\",\"email\":\"pedro@correo.test\"}");
            assertThat(failed.status()).isEqualTo(422);
            assertThat(failed.body().at("/code").asString()).isEqualTo("MAIL_NOT_SENT");
            assertThat(call("GET", "/users", null).body().toString()).doesNotContain("pedro@");
        } finally {
            mail.start();
        }
    }

    @Test
    void elAdministradorPoneNequiLlaveYQr() throws Exception {
        login();
        Answer info = call("PUT", "/payment-info", """
            {"holder":"Marta","nequi":"300 123 4567","key":"@marta","whatsapp":"3225252670"}""");
        assertThat(info.body().at("/nequi").asString()).isEqualTo("3001234567");
        byte[] png = {(byte) 0x89, 'P', 'N', 'G', 1, 2, 3};
        assertThat(upload(png)).isEqualTo(200);
        assertThat(upload("<svg/>".getBytes())).isEqualTo(422);
        HttpResponse<byte[]> qr = http.send(HttpRequest.newBuilder(
            URI.create("http://localhost:" + port + "/api/v1/public/payment-info/qr")).build(),
            HttpResponse.BodyHandlers.ofByteArray());
        assertThat(qr.body()).isEqualTo(png);
        assertThat(qr.headers().firstValue("Content-Type")).contains("image/png");
        assertThat(call("DELETE", "/payment-info/qr", null).body().at("/qrVersion").isNull()).isTrue();
    }

    @Test
    void corrigeYBorraUnViajeSinReservas() throws Exception {
        login();
        String trip = "/trips/" + newTrip();
        Answer changed = call("PUT", trip, """
            {"date":"2099-12-29","time":"18:30","origin":"","destination":"Las Flores","seatCount":30,"fare":90000}""");
        assertThat(changed.body().at("/trip/time").asString()).startsWith("18:30");
        assertThat(call("DELETE", trip, null).status()).isEqualTo(204);
        assertThat(call("GET", trip, null).status()).isEqualTo(404);
    }

    @Test
    void registraYEntregaUnaEncomienda() throws Exception {
        login();
        String body = """
            {"senderName":"Ana","senderPhone":"3001234567","recipientName":"Luis","recipientPhone":"",
             "destination":"Las Flores","departureDate":"2027-02-20","description":"Nevera","weightKg":45.5,
             "price":80000,"paid":false}""";
        Answer created = call("POST", "/parcels", body);
        assertThat(created.status()).isEqualTo(201);
        assertThat(created.body().at("/trackingCode").asString()).matches("MC-\\d{4}");
        String parcel = "/parcels/" + created.body().at("/id").asString();
        assertThat(call("PUT", parcel + "/status", "{\"status\":\"DELIVERED\"}").status()).isEqualTo(409);
        assertThat(call("PUT", parcel + "/status", "{\"status\":\"IN_TRANSIT\"}").status()).isEqualTo(200);
        assertThat(call("PUT", parcel + "/status", "{\"status\":\"DELIVERED\"}").status()).isEqualTo(200);
        assertThat(call("POST", parcel + "/payment", null).body().at("/paidTo").asString()).isEqualTo("marta");
        assertThat(call("PUT", parcel, body.replace("80000", "90000")).status()).isEqualTo(409);
        assertThat(call("DELETE", parcel + "/payment", null).body().at("/paid").asBoolean()).isFalse();
        String guide = created.body().at("/trackingCode").asString();
        Answer tracked = call("GET", "/public/parcels/" + guide.toLowerCase(), null);
        assertThat(tracked.body().at("/status").asString()).isEqualTo("DELIVERED");
        assertThat(tracked.body().toString()).doesNotContain("Ana", "Luis", "Nevera", "80000");
        assertThat(call("GET", "/public/parcels/MC-9999", null).status()).isEqualTo(404);
        assertThat(call("GET", "/parcels", null).body().at("/0/weightKg").asDouble()).isEqualTo(45.5);
    }

    @Test
    void datosMalEscritosRespondenElMotivo() throws Exception {
        login();
        assertThat(call("POST", "/trips", "{\"date\":\"ayer\"}").status()).isEqualTo(400);
        Answer invalid = call("POST", "/trips", """
            {"date":"2026-12-27","origin":"","destination":"","seatCount":40,"fare":100000}""");
        assertThat(invalid.status()).isEqualTo(422);
        assertThat(invalid.body().at("/detail").asString()).isEqualTo("Escribe el destino del viaje.");
    }

    @Test
    void claveIncorrectaNoEntra() throws Exception {
        assertThat(call("POST", "/auth/login", "{\"username\":\"marta\",\"password\":\"otra\"}").status())
            .isEqualTo(422);
        assertThat(call("POST", "/auth/login", "{\"username\":\"nadie\",\"password\":\"otra\"}").status())
            .isEqualTo(422);
        login();
    }

    private void login() throws Exception {
        login("Marta", PASSWORD);
    }

    private JsonNode login(String username, String password) throws Exception {
        token = null;
        Answer answer = call("POST", "/auth/login",
            "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}");
        assertThat(answer.status()).isEqualTo(200);
        token = answer.body().at("/token").asString();
        return answer.body();
    }

    private Answer changePassword(String current, String next) throws Exception {
        return call("POST", "/auth/password",
            "{\"currentPassword\":\"" + current + "\",\"newPassword\":\"" + next + "\"}");
    }

    private static String passwordFromLastMail(String address) throws Exception {
        MimeMessage message = mail.getReceivedMessagesForDomain(address)[mail.getReceivedMessagesForDomain(address).length - 1];
        Matcher found = Pattern.compile("temporal: (\\S+)").matcher((String) message.getContent());
        assertThat(found.find()).isTrue();
        return found.group(1);
    }

    private int upload(byte[] content) throws Exception {
        return http.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/v1/payment-info/qr"))
            .header("Authorization", "Bearer " + token).header("Content-Type", "application/octet-stream")
            .PUT(HttpRequest.BodyPublishers.ofByteArray(content)).build(), HttpResponse.BodyHandlers.discarding())
            .statusCode();
    }

    private String newTrip() throws Exception {
        return call("POST", "/trips", """
            {"date":"2099-12-27","time":null,"origin":"","destination":"Las Flores","seatCount":40,"fare":100000}""")
            .body().at("/trip/id").asString();
    }

    private static String seats(String boardingPoint, int... numbers) {
        return IntStream.of(numbers).mapToObj(n -> """
            {"seat":%d,"name":"José Peña","document":"1002003","phone":"3001234567","boardingPoint":"%s"}"""
            .formatted(n, boardingPoint)).collect(Collectors.joining(",", "{\"seats\":[", "]}"));
    }

    private Answer call(String method, String path, String body) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/v1" + path))
            .header("Content-Type", "application/json")
            .method(method, body == null ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(body));
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        HttpResponse<String> response = http.send(request.build(), HttpResponse.BodyHandlers.ofString());
        return new Answer(response.statusCode(),
            response.body().isBlank() ? JSON.createObjectNode() : JSON.readTree(response.body()));
    }
}
