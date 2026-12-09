package com.microservicioHSest.api.controller;

import com.microservicioHSest.api.dto.ApiResponse;
import com.microservicioHSest.api.dto.PageResponse;
import com.microservicioHSest.api.exception.BadRequestException;
import com.microservicioHSest.api.model.Producto;
import com.microservicioHSest.api.service.ProductoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

/**
 * Expone las operaciones HTTP para consultar y modificar productos. Las rutas
 * REST delegan reglas de negocio al servicio y responden con el formato común
 * {@link ApiResponse}.
 */
@RestController
@RequestMapping("/api/productos")
@CrossOrigin(origins = "*", allowedHeaders = "*", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS})
public class ProductoController {

    /** Registra las solicitudes y errores atendidos por cada endpoint. */
    private static final Logger logger = LoggerFactory.getLogger(ProductoController.class);

    /** Servicio que valida las operaciones y accede a la persistencia. */
    private final ProductoService productoService;

    /** Inyecta el servicio de productos administrado por Spring. */
    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    /**
     * Atiende GET /api/productos. Los navegadores que aceptan HTML se envían al
     * panel visual; los clientes que aceptan JSON reciben el resultado paginado.
     *
     * @param acceptHeader tipos de contenido que puede procesar el cliente
     * @param page Número de página (base 0, por defecto 0)
     * @param size Cantidad de elementos por página (por defecto 10)
     * @return redirección al panel para HTML o respuesta JSON paginada
     */
    @GetMapping
    public ResponseEntity<?> consultarProductos(
            @RequestHeader(value = HttpHeaders.ACCEPT, required = false) String acceptHeader,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        if (acceptsHtml(acceptHeader)) {
            return ResponseEntity.status(HttpStatus.FOUND)
                    .location(URI.create("/"))
                    .build();
        }

        logger.info("Recibida petición GET /api/productos?page={}&size={}", page, size);

        try {
            PageResponse<Producto> resultado = productoService.consultarProductos(page, size);
            logger.info("Consulta de productos realizada con éxito para la página {} y tamaño {}", page, size);
            return ResponseEntity.ok(ApiResponse.success("Consulta de productos realizada exitosamente", resultado));
        } catch (BadRequestException e) {
            logger.warn("Error 400 Bad Request en consultarProductos: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(HttpStatus.BAD_REQUEST.value(), e.getMessage()));
        } catch (Exception e) {
            logger.error("Error 500 Internal Server Error en consultarProductos: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Error interno al procesar la consulta de productos: " + e.getMessage()));
        }
    }

    /**
     * Atiende GET /api/productos/{id} y devuelve el producto solicitado.
     *
     * @param id Identificador numérico del producto
     * @return respuesta con el producto encontrado o con el error de consulta
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Producto>> consultarProductoPorId(@PathVariable int id) {
        logger.info("Recibida petición GET /api/productos/{}", id);

        try {
            Producto producto = productoService.consultarProductoPorId(id);
            logger.info("Producto con ID {} consultado exitosamente", id);
            return ResponseEntity.ok(ApiResponse.success("Producto encontrado exitosamente", producto));
        } catch (BadRequestException e) {
            logger.warn("Error 400 Bad Request en consultarProductoPorId con id={}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(HttpStatus.BAD_REQUEST.value(), e.getMessage()));
        } catch (Exception e) {
            logger.error("Error 500 Internal Server Error en consultarProductoPorId con id={}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Error interno al consultar el producto con ID " + id + ": " + e.getMessage()));
        }
    }

    /**
     * Atiende POST /api/productos, valida el cuerpo y crea una fila nueva.
     *
     * @param producto Datos del producto a crear
     * @return respuesta HTTP 201 con el producto y su ID generado
     */
    @PostMapping
    public ResponseEntity<ApiResponse<Producto>> crearProducto(@RequestBody Producto producto) {
        logger.info("Recibida petición POST /api/productos");

        try {
            Producto creado = productoService.crearProducto(producto);
            logger.info("Producto creado exitosamente con ID {}", creado.getId());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new ApiResponse<>(HttpStatus.CREATED.value(), "Producto creado exitosamente", creado));
        } catch (BadRequestException e) {
            logger.warn("Error 400 Bad Request en crearProducto: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(HttpStatus.BAD_REQUEST.value(), e.getMessage()));
        } catch (Exception e) {
            logger.error("Error 500 Internal Server Error en crearProducto: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Error interno al crear el producto: " + e.getMessage()));
        }
    }

    /**
     * Atiende PUT /api/productos/{id} y reemplaza los datos editables del producto.
     *
     * @param id Identificador numérico del producto
     * @param producto Nuevos datos del producto
     * @return respuesta con el producto actualizado
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Producto>> actualizarProducto(@PathVariable int id, @RequestBody Producto producto) {
        logger.info("Recibida petición PUT /api/productos/{}", id);

        try {
            Producto actualizado = productoService.actualizarProducto(id, producto);
            logger.info("Producto con ID {} actualizado exitosamente", id);
            return ResponseEntity.ok(ApiResponse.success("Producto con ID " + id + " actualizado exitosamente", actualizado));
        } catch (BadRequestException e) {
            logger.warn("Error 400 Bad Request en actualizarProducto con id={}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(HttpStatus.BAD_REQUEST.value(), e.getMessage()));
        } catch (Exception e) {
            logger.error("Error 500 Internal Server Error en actualizarProducto con id={}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Error interno al actualizar el producto con ID " + id + ": " + e.getMessage()));
        }
    }

    /**
     * Atiende DELETE /api/productos/{id} y elimina la fila si existe.
     *
     * @param id Identificador numérico del producto
     * @return respuesta que confirma la eliminación o describe el error
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminarProducto(@PathVariable int id) {
        logger.info("Recibida petición DELETE /api/productos/{}", id);

        try {
            productoService.eliminarProducto(id);
            logger.info("Producto con ID {} eliminado exitosamente desde el controlador", id);
            return ResponseEntity.ok(ApiResponse.success("Producto con ID " + id + " eliminado exitosamente", null));
        } catch (BadRequestException e) {
            logger.warn("Error 400 Bad Request en eliminarProducto con id={}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(HttpStatus.BAD_REQUEST.value(), e.getMessage()));
        } catch (Exception e) {
            logger.error("Error 500 Internal Server Error en eliminarProducto con id={}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            "Error interno al eliminar el producto con ID " + id + ": " + e.getMessage()));
        }
    }

    /**
     * Detecta si el cliente solicita HTML de forma explícita, sin tratar un
     * comodín de aceptación general usado por clientes REST como solicitud web.
     *
     * @param acceptHeader encabezado Accept recibido; puede no estar presente
     * @return {@code true} cuando el cliente acepta text/html o text/*
     */
    private boolean acceptsHtml(String acceptHeader) {
        if (acceptHeader == null) {
            return false;
        }

        return MediaType.parseMediaTypes(acceptHeader).stream().anyMatch(mediaType ->
                "text".equalsIgnoreCase(mediaType.getType())
                        && ("html".equalsIgnoreCase(mediaType.getSubtype())
                        || "*".equals(mediaType.getSubtype()))
                        && mediaType.getQualityValue() > 0);
    }
}
