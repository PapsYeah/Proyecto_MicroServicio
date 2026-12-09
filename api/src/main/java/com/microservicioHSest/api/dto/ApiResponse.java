package com.microservicioHSest.api.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

/**
 * Sobre común de las respuestas REST. Mantiene el código HTTP, un mensaje claro,
 * los datos opcionales y la hora en que se generó la respuesta.
 *
 * @param <T> tipo de contenido devuelto en el campo {@code data}
 */
public class ApiResponse<T> {

    /** Momento de creación, serializado como fecha y hora ISO sin zona horaria. */
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime timestamp;
    /** Código HTTP comunicado también en el cuerpo JSON. */
    private int status;
    /** Descripción legible del resultado o del error. */
    private String message;
    /** Resultado específico de la operación; es nulo en errores sin contenido. */
    private T data;

    /** Constructor vacío usado por herramientas de serialización. */
    public ApiResponse() {
        this.timestamp = LocalDateTime.now();
    }

    /** Crea una respuesta y fija el timestamp al momento de construirla. */
    public ApiResponse(int status, String message, T data) {
        this.timestamp = LocalDateTime.now();
        this.status = status;
        this.message = message;
        this.data = data;
    }

    /** Construye una respuesta exitosa HTTP 200 con los datos indicados. */
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(200, message, data);
    }

    /** Construye una respuesta de error sin contenido asociado. */
    public static <T> ApiResponse<T> error(int status, String message) {
        return new ApiResponse<>(status, message, null);
    }

    /** Construye una respuesta de error que también incluye datos adicionales. */
    public static <T> ApiResponse<T> error(int status, String message, T data) {
        return new ApiResponse<>(status, message, data);
    }

    /** Devuelve la fecha y hora de creación de esta respuesta. */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    /** Actualiza la fecha y hora de la respuesta. */
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    /** Devuelve el código HTTP incluido en la respuesta. */
    public int getStatus() {
        return status;
    }

    /** Establece el código HTTP incluido en la respuesta. */
    public void setStatus(int status) {
        this.status = status;
    }

    /** Devuelve el mensaje legible del resultado. */
    public String getMessage() {
        return message;
    }

    /** Establece el mensaje legible del resultado. */
    public void setMessage(String message) {
        this.message = message;
    }

    /** Devuelve los datos específicos de la operación. */
    public T getData() {
        return data;
    }

    /** Establece los datos que se serializarán en el campo {@code data}. */
    public void setData(T data) {
        this.data = data;
    }
}
