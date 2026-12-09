package com.microservicioHSest.api.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Define las reglas CORS globales para permitir que clientes web de otros orígenes
 * accedan a los endpoints de la API.
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    /** Registra cuándo se aplican las políticas globales de CORS. */
    private static final Logger logger = LoggerFactory.getLogger(CorsConfig.class);

    @Override
    /**
     * Registra los métodos y encabezados HTTP que se aceptan desde otros orígenes.
     * Las credenciales se desactivan porque se permiten orígenes arbitrarios.
     *
     * @param registry registro de configuraciones CORS de Spring MVC
     */
    public void addCorsMappings(CorsRegistry registry) {
        logger.info("Configurando políticas CORS para permitir peticiones externas");
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH", "HEAD")
                .allowedHeaders("*")
                .allowCredentials(false)
                .maxAge(3600);
    }
}
