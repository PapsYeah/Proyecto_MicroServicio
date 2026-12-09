package com.microservicioHSest.api.exception;

/**
 * Excepción de negocio para datos o parámetros inválidos; el manejador global
 * la convierte en una respuesta HTTP 400.
 */
public class BadRequestException extends RuntimeException {

    /**
     * Crea el error conservando el mensaje que se devolverá al cliente.
     *
     * @param message explicación del dato inválido
     */
    public BadRequestException(String message) {
        super(message);
    }
}
