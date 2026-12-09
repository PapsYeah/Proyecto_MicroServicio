package com.microservicioHSest.api.service;

import com.microservicioHSest.api.dto.PageResponse;
import com.microservicioHSest.api.model.Producto;

/** Contrato de operaciones de negocio disponibles para gestionar productos. */
public interface ProductoService {

    /** Devuelve una página de productos y valida los parámetros de paginación. */
    PageResponse<Producto> consultarProductos(int page, int size);

    /** Busca un producto por identificador o informa que no existe. */
    Producto consultarProductoPorId(int id);

    /** Valida y persiste un producto nuevo. */
    Producto crearProducto(Producto producto);

    /** Valida y reemplaza los datos de un producto existente. */
    Producto actualizarProducto(int id, Producto producto);

    /** Elimina un producto existente después de validar su identificador. */
    void eliminarProducto(int id);
}
