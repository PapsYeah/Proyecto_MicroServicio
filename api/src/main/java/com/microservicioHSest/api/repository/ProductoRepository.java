package com.microservicioHSest.api.repository;

import com.microservicioHSest.api.model.Producto;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de persistencia JDBC para separar las consultas SQL de la lógica
 * de negocio del servicio.
 */
public interface ProductoRepository {

    /** Consulta los productos de una página, con índices de página desde cero. */
    List<Producto> findAll(int page, int size);

    /** Cuenta cuántos productos hay en la tabla. */
    long count();

    /** Busca un producto y devuelve vacío si el ID no existe. */
    Optional<Producto> findById(int id);

    /** Comprueba si hay una fila con el identificador indicado. */
    boolean existsById(int id);

    /** Inserta un producto y devuelve el objeto con su ID generado. */
    Producto save(Producto producto);

    /** Actualiza todos los campos editables y devuelve filas afectadas. */
    int update(Producto producto);

    /** Borra un producto y devuelve filas afectadas. */
    int deleteById(int id);
}
