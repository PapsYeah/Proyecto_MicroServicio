package com.microservicioHSest.api.exception;

/**
 * Excepción para una entidad que no existe; el manejador global la representa
 * como HTTP 404.
 */
public class ResourceNotFoundException extends RuntimeException {

    /**
     * Crea el error con una descripción del recurso ausente.
     *
     * @param message explicación del recurso que no se encontró
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
