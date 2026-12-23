package com.martacotera.bootstrap.web;

import java.time.Duration;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.CacheControl;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Entrega la pagina de Angular cuando va dentro del mismo servicio, como en Render. Con Docker Compose la entrega
 * nginx y esto no se usa.
 */
@Configuration(proxyBeanMethods = false)
public class PaginaWebConfiguration implements WebMvcConfigurer {

    /** Las rutas las resuelve Angular: al abrirlas directo se entrega siempre la misma pagina. */
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        for (String route : new String[] {"/panel", "/panel/**", "/viaje/*", "/reserva/*"}) {
            registry.addViewController(route).setViewName("forward:/index.html");
        }
    }

    /** Cada version de estos archivos tiene otro nombre, asi que el navegador puede guardarlos. */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/*.js", "/*.css").addResourceLocations("classpath:/static/")
            .setCacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePublic().immutable());
    }
}
