/*
 * Pruebas aisladas de los endpoints REST: sustituyen el servicio por un mock y
 * verifican rutas, negociación HTML/JSON, códigos HTTP y estructura de respuesta.
 */
package com.microservicioHSest.api.controller;

import com.microservicioHSest.api.dto.PageResponse;
import com.microservicioHSest.api.exception.BadRequestException;
import com.microservicioHSest.api.exception.GlobalExceptionHandler;
import com.microservicioHSest.api.model.Producto;
import com.microservicioHSest.api.service.ProductoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Comprueba el contrato HTTP del controlador sin conectarse a MySQL. */
class ProductoControllerTest {

    /** Cliente simulado para enviar solicitudes HTTP al controlador en memoria. */
    private MockMvc mockMvc;
    /** Servicio simulado que permite definir resultados y errores de cada escenario. */
    private ProductoService productoService;

    /** Crea un mock nuevo y registra el manejador global de errores antes de cada prueba. */
    @BeforeEach
    void setUp() {
        productoService = Mockito.mock(ProductoService.class);
        ProductoController controller = new ProductoController(productoService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("GET /api/productos - Debería retornar 200 con respuesta paginada")
    void testConsultarProductosExitoso() throws Exception {
        Producto p1 = new Producto(1, "Laptop Gamer", "Intel i7", 1200.0, 10.0, true);
        Producto p2 = new Producto(2, "Monitor 27", "144Hz", 250.0, 20.0, true);
        PageResponse<Producto> pageResponse = new PageResponse<>(List.of(p1, p2), 0, 10, 2);

        Mockito.when(productoService.consultarProductos(0, 10)).thenReturn(pageResponse);

        mockMvc.perform(get("/api/productos")
                        .param("page", "0")
                        .param("size", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.content", hasSize(2)))
                .andExpect(jsonPath("$.data.content[0].nombre").value("Laptop Gamer"))
                .andExpect(jsonPath("$.data.totalElements").value(2));
    }

    @Test
    @DisplayName("GET /api/productos - Navegador HTML debería redirigir al panel CRUD")
    void testNavegadorHtmlRedirigeAlPanelCrud() throws Exception {
        mockMvc.perform(get("/api/productos")
                        .header(HttpHeaders.ACCEPT, MediaType.TEXT_HTML_VALUE))
                .andExpect(status().isFound())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.header()
                        .string(HttpHeaders.LOCATION, "/"));
    }

    @Test
    @DisplayName("GET /api/productos - Debería retornar 400 Bad Request cuando la página es negativa")
    void testConsultarProductosPaginaNegativa() throws Exception {
        Mockito.when(productoService.consultarProductos(-1, 10))
                .thenThrow(new BadRequestException("El número de página no puede ser menor a 0."));

        mockMvc.perform(get("/api/productos")
                        .param("page", "-1")
                        .param("size", "10"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("El número de página no puede ser menor a 0")));
    }

    @Test
    @DisplayName("DELETE /api/productos/{id} - Debería retornar 200 al eliminar producto existente")
    void testEliminarProductoExitoso() throws Exception {
        doNothing().when(productoService).eliminarProducto(1);

        mockMvc.perform(delete("/api/productos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value(containsString("eliminado exitosamente")));
    }

    @Test
    @DisplayName("DELETE /api/productos/{id} - Debería retornar 400 Bad Request cuando el producto no existe")
    void testEliminarProductoInexistente() throws Exception {
        doThrow(new BadRequestException("No se puede eliminar el producto: No existe ningún producto con el ID 999."))
                .when(productoService).eliminarProducto(999);

        mockMvc.perform(delete("/api/productos/999"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("No existe ningún producto con el ID 999")));
    }

    @Test
    @DisplayName("DELETE /api/productos/{id} - Debería retornar 500 cuando ocurre un error en el servidor o BD")
    void testEliminarProductoErrorServidor() throws Exception {
        doThrow(new RuntimeException("Conexión perdida con la base de datos"))
                .when(productoService).eliminarProducto(anyInt());

        mockMvc.perform(delete("/api/productos/5"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value(containsString("Conexión perdida con la base de datos")));
    }

    @Test
    @DisplayName("GET /api/productos/{id} - Debería retornar 200 con el producto encontrado")
    void testConsultarProductoPorIdExitoso() throws Exception {
        Producto p = new Producto(1, "Laptop Gamer", "Intel i7", 1200.0, 10.0, true);
        Mockito.when(productoService.consultarProductoPorId(1)).thenReturn(p);

        mockMvc.perform(get("/api/productos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.nombre").value("Laptop Gamer"));
    }

    @Test
    @DisplayName("GET /api/productos/{id} - Debería retornar 400 Bad Request cuando el producto no existe")
    void testConsultarProductoPorIdInexistente() throws Exception {
        Mockito.when(productoService.consultarProductoPorId(999))
                .thenThrow(new BadRequestException("No existe ningún producto con el ID 999."));

        mockMvc.perform(get("/api/productos/999"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("No existe ningún producto con el ID 999")));
    }

    @Test
    @DisplayName("POST /api/productos - Debería retornar 201 Created al crear producto")
    void testCrearProductoExitoso() throws Exception {
        Producto creado = new Producto(1, "Teclado", "Mecánico", 65.0, 10.0, true);
        Mockito.when(productoService.crearProducto(any(Producto.class))).thenReturn(creado);

        String json = "{\"nombre\":\"Teclado\",\"descripcion\":\"Mecánico\",\"precio\":65.0,\"cantidad\":10.0,\"estado\":true}";

        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.nombre").value("Teclado"));
    }

    @Test
    @DisplayName("PUT /api/productos/{id} - Debería retornar 200 al actualizar producto existente")
    void testActualizarProductoExitoso() throws Exception {
        Producto actualizado = new Producto(1, "Teclado Pro", "Mecánico RGB", 80.0, 15.0, true);
        Mockito.when(productoService.actualizarProducto(eq(1), any(Producto.class))).thenReturn(actualizado);

        String json = "{\"nombre\":\"Teclado Pro\",\"descripcion\":\"Mecánico RGB\",\"precio\":80.0,\"cantidad\":15.0,\"estado\":true}";

        mockMvc.perform(put("/api/productos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.nombre").value("Teclado Pro"))
                .andExpect(jsonPath("$.data.precio").value(80.0));
    }

    @Test
    @DisplayName("POST /api/productos - Debería aceptar id nulo en JSON y retornar 201 Created")
    void testCrearProductoConIdNulo() throws Exception {
        Producto creado = new Producto(2, "Mouse", "Óptico", 25.0, 5.0, true);
        Mockito.when(productoService.crearProducto(any(Producto.class))).thenReturn(creado);

        String json = "{\"id\":null,\"nombre\":\"Mouse\",\"descripcion\":\"Óptico\",\"precio\":25.0,\"cantidad\":5.0,\"estado\":true}";

        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.data.id").value(2));
    }

    @Test
    @DisplayName("GlobalExceptionHandler - Debería retornar 404 Not Found para NoResourceFoundException")
    void testRecursoEstaticoNoEncontradoRetorna404() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        var response = handler.handleNoResourceFoundException(
                new NoResourceFoundException(HttpMethod.GET, "/favicon.ico", "favicon.ico"));

        org.junit.jupiter.api.Assertions.assertEquals(404, response.getStatusCode().value());
        org.junit.jupiter.api.Assertions.assertNotNull(response.getBody());
        org.junit.jupiter.api.Assertions.assertEquals(404, response.getBody().getStatus());
    }
}
