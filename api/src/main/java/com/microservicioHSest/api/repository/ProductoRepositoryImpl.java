package com.microservicioHSest.api.repository;

import com.microservicioHSest.api.model.Producto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

/**
 * Ejecuta las operaciones de persistencia sobre la tabla MySQL {@code products}
 * usando consultas parametrizadas con {@link JdbcTemplate}.
 */
@Repository
public class ProductoRepositoryImpl implements ProductoRepository {

    /** Registra las consultas SQL para facilitar el diagnóstico. */
    private static final Logger logger = LoggerFactory.getLogger(ProductoRepositoryImpl.class);

    /** Columnas de la tabla mapeadas al modelo {@link Producto}. */
    private static final String COLUMNAS = "id, name, description, price, stock, estado";

    /** Cliente JDBC de Spring que administra conexiones y parámetros SQL. */
    private final JdbcTemplate jdbcTemplate;

    /** Convierte cada fila de la consulta MySQL en un objeto de dominio. */
    private final RowMapper<Producto> rowMapper = (rs, rowNum) -> new Producto(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("description"),
            rs.getDouble("price"),
            rs.getDouble("stock"),
            rs.getBoolean("estado")
    );

    /** Recibe el acceso a JDBC configurado por Spring Boot. */
    public ProductoRepositoryImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Aplica el límite y desplazamiento calculado a partir del índice de página.
     * Los valores se pasan como parámetros para no concatenarlos en el SQL.
     *
     * @param page índice de página basado en cero
     * @param size máximo de filas que se devolverán
     * @return productos de la página
     */
    @Override
    public List<Producto> findAll(int page, int size) {
        int offset = page * size;
        String sql = "SELECT " + COLUMNAS + " FROM products LIMIT ? OFFSET ?";
        logger.debug("Ejecutando SQL findAll: {} con LIMIT={} OFFSET={}", sql, size, offset);
        return jdbcTemplate.query(sql, rowMapper, size, offset);
    }

    /**
     * Cuenta todas las filas para que el servicio construya los metadatos de paginación.
     *
     * @return total de productos registrados
     */
    @Override
    public long count() {
        String sql = "SELECT COUNT(*) FROM products";
        logger.debug("Ejecutando SQL count: {}", sql);
        Long total = jdbcTemplate.queryForObject(sql, Long.class);
        return (total != null) ? total : 0L;
    }

    /**
     * Busca una fila por su clave primaria. La excepción de resultado vacío de
     * JDBC se traduce a {@link Optional#empty()}.
     *
     * @param id clave primaria buscada
     * @return producto encontrado o vacío
     */
    @Override
    public Optional<Producto> findById(int id) {
        String sql = "SELECT " + COLUMNAS + " FROM products WHERE id = ?";
        logger.debug("Ejecutando SQL findById: {} con id={}", sql, id);
        try {
            Producto producto = jdbcTemplate.queryForObject(sql, rowMapper, id);
            return Optional.ofNullable(producto);
        } catch (EmptyResultDataAccessException e) {
            logger.debug("No se encontró producto con id={}", id);
            return Optional.empty();
        }
    }

    /**
     * Usa un conteo para comprobar existencia sin cargar todas las columnas.
     *
     * @param id clave primaria comprobada
     * @return {@code true} si hay al menos una fila con ese ID
     */
    @Override
    public boolean existsById(int id) {
        String sql = "SELECT COUNT(*) FROM products WHERE id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, id);
        return count != null && count > 0;
    }

    /**
     * Inserta los datos de negocio y solicita a JDBC la clave autogenerada para
     * devolver el objeto con su ID asignado.
     *
     * @param producto valores que se insertarán
     * @return producto con su clave generada cuando el driver la proporciona
     */
    @Override
    public Producto save(Producto producto) {
        String sql = "INSERT INTO products (name, description, price, stock, estado) VALUES (?, ?, ?, ?, ?)";
        logger.debug("Ejecutando SQL save: {} con nombre={}", sql, producto.getNombre());
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            // Se solicitan las claves generadas para recuperar el ID AUTO_INCREMENT.
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, producto.getNombre());
            ps.setString(2, producto.getDescripcion());
            ps.setDouble(3, producto.getPrecio());
            ps.setInt(4, (int) producto.getCantidad());
            ps.setBoolean(5, producto.isEstado());
            return ps;
        }, keyHolder);
        if (keyHolder.getKey() != null) {
            producto.setId(keyHolder.getKey().intValue());
        }
        return producto;
    }

    /**
     * Actualiza todos los campos editables de la fila identificada por el producto.
     *
     * @param producto objeto con el ID y los nuevos valores
     * @return número de filas afectadas por MySQL
     */
    @Override
    public int update(Producto producto) {
        String sql = "UPDATE products SET name = ?, description = ?, price = ?, stock = ?, estado = ? WHERE id = ?";
        logger.debug("Ejecutando SQL update: {} con id={}", sql, producto.getId());
        return jdbcTemplate.update(sql,
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getPrecio(),
                (int) producto.getCantidad(),
                producto.isEstado(),
                producto.getId());
    }

    /**
     * Elimina la fila asociada al ID.
     *
     * @param id clave primaria de la fila que se eliminará
     * @return número de filas eliminadas
     */
    @Override
    public int deleteById(int id) {
        String sql = "DELETE FROM products WHERE id = ?";
        logger.debug("Ejecutando SQL deleteById: {} con id={}", sql, id);
        return jdbcTemplate.update(sql, id);
    }
}
