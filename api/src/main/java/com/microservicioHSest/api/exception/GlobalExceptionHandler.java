package com.microservicioHSest.api.exception;

import com.microservicioHSest.api.dto.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Centraliza la conversión de excepciones de controladores, servicios y acceso a
 * datos en respuestas HTTP con el formato común {@link ApiResponse}.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** Registra errores sin exponer trazas internas en la respuesta HTTP. */
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Convierte errores de validación o reglas de negocio en HTTP 400.
     *
     * @param ex excepción con el motivo del rechazo
     * @return respuesta estandarizada con código 400
     */
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiResponse<Void>> handleBadRequestException(BadRequestException ex) {
        logger.warn("Petición inválida (400 Bad Request): {}", ex.getMessage());
        ApiResponse<Void> response = ApiResponse.error(HttpStatus.BAD_REQUEST.value(), ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * Convierte la ausencia de un recurso en HTTP 404.
     *
     * @param ex excepción que describe el recurso ausente
     * @return respuesta estandarizada con código 404
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleResourceNotFoundException(ResourceNotFoundException ex) {
        logger.warn("Recurso no encontrado (404 Not Found): {}", ex.getMessage());
        ApiResponse<Void> response = ApiResponse.error(HttpStatus.NOT_FOUND.value(), ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    /**
     * Maneja JSON mal formado o valores cuyo formato no puede convertirse al modelo.
     *
     * @param ex error producido al deserializar el cuerpo HTTP
     * @return respuesta estandarizada con código 400
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Void>> handleUnreadableBody(HttpMessageNotReadableException ex) {
        logger.warn("Cuerpo de la petición ilegible (400 Bad Request): {}", ex.getMessage());
        ApiResponse<Void> response = ApiResponse.error(HttpStatus.BAD_REQUEST.value(),
                "El cuerpo de la petición no es un JSON válido o tiene valores con formato incorrecto (la fecha debe ser yyyy-MM-dd).");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * Explica qué parámetro falló cuando, por ejemplo, un ID no es numérico.
     *
     * @param ex excepción con nombre, valor y tipo esperado del parámetro
     * @return respuesta estandarizada con código 400
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Void>> handleTypeMismatchException(MethodArgumentTypeMismatchException ex) {
        String mensaje = String.format("El parámetro '%s' con valor '%s' no es válido. Se esperaba un tipo: %s",
                ex.getName(), ex.getValue(), ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "desconocido");
        logger.warn("Error de tipo en argumento (400 Bad Request): {}", mensaje);
        ApiResponse<Void> response = ApiResponse.error(HttpStatus.BAD_REQUEST.value(), mensaje);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * Convierte argumentos inválidos no representados por una excepción propia en HTTP 400.
     *
     * @param ex excepción con el motivo de la entrada inválida
     * @return respuesta estandarizada con código 400
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Void>> handleIllegalArgumentException(IllegalArgumentException ex) {
        logger.warn("Argumento ilegal (400 Bad Request): {}", ex.getMessage());
        ApiResponse<Void> response = ApiResponse.error(HttpStatus.BAD_REQUEST.value(), ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * Registra el detalle técnico del fallo JDBC y devuelve un error HTTP 500.
     *
     * @param ex excepción de acceso a la base de datos
     * @return respuesta estandarizada con código 500
     */
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ApiResponse<Void>> handleDataAccessException(DataAccessException ex) {
        logger.error("Error en base de datos (500 Internal Server Error): {}", ex.getMessage(), ex);
        String detalle = ex.getMostSpecificCause() != null ? ex.getMostSpecificCause().getMessage() : ex.getMessage();
        ApiResponse<Void> response = ApiResponse.error(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Error en la base de datos: " + detalle);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    /**
     * Maneja peticiones a recursos estáticos inexistentes (por ejemplo /favicon.ico) como 404 Not Found.
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNoResourceFoundException(NoResourceFoundException ex) {
        logger.debug("Recurso estático no encontrado (404 Not Found): {}", ex.getResourcePath());
        ApiResponse<Void> response = ApiResponse.error(HttpStatus.NOT_FOUND.value(),
                "Recurso no encontrado: /" + ex.getResourcePath());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    /**
     * Último recurso para fallos no cubiertos por manejadores más específicos.
     *
     * @param ex excepción inesperada
     * @return respuesta estandarizada con código 500
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGenericException(Exception ex) {
        logger.error("Error no controlado en el servidor (500 Internal Server Error): {}", ex.getMessage(), ex);
        ApiResponse<Void> response = ApiResponse.error(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Ocurrió un error interno en el servidor: " + ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}
