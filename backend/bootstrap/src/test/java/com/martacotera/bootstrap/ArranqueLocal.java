package com.martacotera.bootstrap;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.boot.builder.SpringApplicationBuilder;

/**
 * La aplicacion en el equipo de desarrollo, sin Docker: trae su propio PostgreSQL y guarda los datos en la carpeta del
 * usuario ({@code .viajes-marta-cotera}) o en la que diga DATOS_LOCALES. No va en el jar, porque esta en las pruebas.
 */
public final class ArranqueLocal {

    private ArranqueLocal() {
    }

    public static void main(String[] args) throws Exception {
        String folder = System.getenv("DATOS_LOCALES");
        Path data = folder == null ? Path.of(System.getProperty("user.home"), ".viajes-marta-cotera") : Path.of(folder);
        Files.createDirectories(data);
        EmbeddedPostgres postgres = EmbeddedPostgres.builder()
            .setDataDirectory(data).setCleanDataDirectory(false)
            .setLocaleConfig("encoding", "UTF8").setLocaleConfig("locale", "C").setPort(5439).start();
        System.setProperty("DB_URL", postgres.getJdbcUrl("postgres", "postgres"));
        new SpringApplicationBuilder(ViajesMartaCoteraApplication.class).profiles("local").run(args);
    }
}
