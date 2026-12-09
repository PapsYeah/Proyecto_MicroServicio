package com.microservicioHSest.api.service;

import com.microservicioHSest.api.dto.PageResponse;
import com.microservicioHSest.api.exception.BadRequestException;
import com.microservicioHSest.api.model.Producto;
import com.microservicioHSest.api.repository.ProductoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Implementa las reglas de negocio de productos: valida entradas, coordina el
 * repositorio y traduce fallos JDBC a errores comprensibles para la API.
 */
@Service
public class ProductoServiceImpl implements ProductoService {

    /** Registra el inicio, resultado y causas de error de cada operación. */
    private static final Logger logger = LoggerFactory.getLogger(ProductoServiceImpl.class);

    /** Abstracción de persistencia usada por las operaciones de negocio. */
    private final ProductoRepository productoRepository;

    /** Inyecta el repositorio que ejecuta las consultas SQL. */
    public ProductoServiceImpl(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    /**
     * Valida la paginación, carga los productos y cuenta el total para calcular
     * los metadatos de la respuesta.
     *
     * @param page índice de página basado en cero
     * @param size número de filas solicitado
     * @return elementos y metadatos de paginación
     */
    @Override
    public PageResponse<Producto> consultarProductos(int page, int size) {
        logger.info("Iniciando consulta paginada de productos - Página: {}, Tamaño: {}", page, size);

        // Validación de parámetros para código 400
        if (page < 0) {
            logger.warn("Parámetro inválido: página negativa ({})", page);
            throw new BadRequestException("El número de página no puede ser menor a 0.");
        }

        if (size <= 0) {
            logger.warn("Parámetro inválido: tamaño menor o igual a cero ({})", size);
            throw new BadRequestException("El tamaño de página debe ser un número mayor a 0.");
        }

        try {
            List<Producto> productos = productoRepository.findAll(page, size);
            long total = productoRepository.count();

            logger.info("Consulta paginada exitosa. Se encontraron {} productos de un total de {}.", productos.size(), total);
            return new PageResponse<>(productos, page, size, total);
        } catch (DataAccessException e) {
            // Conserva en logs la causa SQL y propaga un mensaje de negocio al controlador.
            logger.error("Error de acceso a datos al consultar productos paginados: {}", e.getMessage(), e);
            throw new RuntimeException("Error en la base de datos al consultar los productos: " + e.getMostSpecificCause().getMessage(), e);
        } catch (Exception e) {
            logger.error("Error inesperado al consultar productos paginados: {}", e.getMessage(), e);
            throw new RuntimeException("Error inesperado en el servidor al consultar los productos.", e);
        }
    }

    /**
     * Comprueba el ID antes de consultar y devuelve un error de negocio si no
     * existe el producto.
     *
     * @param id identificador positivo del producto
     * @return producto encontrado
     */
    @Override
    public Producto consultarProductoPorId(int id) {
        logger.info("Iniciando consulta del producto con ID: {}", id);

        if (id <= 0) {
            logger.warn("Parámetro de ID inválido: {}", id);
            throw new BadRequestException("El ID del producto debe ser un entero positivo mayor a 0.");
        }

        try {
            return productoRepository.findById(id)
                    .orElseThrow(() -> {
                        logger.warn("No se encontró ningún producto con el ID: {}", id);
                        return new BadRequestException("No existe ningún producto con el ID " + id + ".");
                    });
        } catch (BadRequestException e) {
            throw e;
        } catch (DataAccessException e) {
            logger.error("Error de acceso a datos al consultar el producto con ID {}: {}", id, e.getMessage(), e);
            throw new RuntimeException("Error en la base de datos al consultar el producto: " + e.getMostSpecificCause().getMessage(), e);
        } catch (Exception e) {
            logger.error("Error inesperado al consultar el producto con ID {}: {}", id, e.getMessage(), e);
            throw new RuntimeException("Error inesperado en el servidor al consultar el producto.", e);
        }
    }

    /**
     * Valida los campos editables y persiste un producto nuevo.
     *
     * @param producto datos recibidos en la petición
     * @return producto guardado, incluido el ID generado por MySQL
     */
    @Override
    public Producto crearProducto(Producto producto) {
        logger.info("Iniciando creación de producto");
        validarProducto(producto);

        try {
            Producto creado = productoRepository.save(producto);
            logger.info("Producto creado exitosamente con ID: {}", creado.getId());
            return creado;
        } catch (DataAccessException e) {
            logger.error("Error de acceso a datos al crear el producto: {}", e.getMessage(), e);
            throw new RuntimeException("Error en la base de datos al crear el producto: " + e.getMostSpecificCause().getMessage(), e);
        } catch (Exception e) {
            logger.error("Error inesperado al crear el producto: {}", e.getMessage(), e);
            throw new RuntimeException("Error inesperado en el servidor al crear el producto.", e);
        }
    }

    /**
     * Verifica el identificador y el cuerpo, confirma que la fila existe y luego
     * reemplaza sus campos editables.
     *
     * @param id producto que se va a actualizar
     * @param producto nuevos valores recibidos
     * @return producto actualizado con el ID de la ruta
     */
    @Override
    public Producto actualizarProducto(int id, Producto producto) {
        logger.info("Iniciando actualización para el producto con ID: {}", id);

        if (id <= 0) {
            logger.warn("Parámetro de ID inválido: {}", id);
            throw new BadRequestException("El ID del producto debe ser un entero positivo mayor a 0.");
        }
        validarProducto(producto);

        try {
            boolean existe = productoRepository.existsById(id);
            if (!existe) {
                logger.warn("Intento de actualizar producto inexistente con ID: {}", id);
                throw new BadRequestException("No se puede actualizar el producto: No existe ningún producto con el ID " + id + ".");
            }

            // El ID de la URL prevalece sobre cualquier ID enviado en el JSON.
            producto.setId(id);
            int filasAfectadas = productoRepository.update(producto);
            if (filasAfectadas > 0) {
                logger.info("Producto con ID {} actualizado exitosamente.", id);
                return producto;
            } else {
                logger.warn("No se pudo actualizar el producto con ID {}, no se afectaron filas.", id);
                throw new BadRequestException("No fue posible actualizar el producto con ID " + id + ".");
            }
        } catch (BadRequestException e) {
            throw e;
        } catch (DataAccessException e) {
            logger.error("Error de acceso a datos al actualizar el producto con ID {}: {}", id, e.getMessage(), e);
            throw new RuntimeException("Error en la base de datos al actualizar el producto: " + e.getMostSpecificCause().getMessage(), e);
        } catch (Exception e) {
            logger.error("Error inesperado al actualizar el producto con ID {}: {}", id, e.getMessage(), e);
            throw new RuntimeException("Error inesperado en el servidor al actualizar el producto.", e);
        }
    }

    /**
     * Rechaza cuerpos nulos, nombres vacíos, precios negativos y stocks que no
     * sean enteros representables como {@code int}, antes de llegar al repositorio.
     *
     * @param producto datos que se validarán
     */
    private void validarProducto(Producto producto) {
        if (producto == null) {
            throw new BadRequestException("Los datos del producto son obligatorios.");
        }
        if (producto.getNombre() == null || producto.getNombre().trim().isEmpty()) {
            throw new BadRequestException("El nombre del producto es obligatorio.");
        }
        if (producto.getPrecio() < 0) {
            throw new BadRequestException("El precio del producto no puede ser negativo.");
        }
        if (producto.getCantidad() < 0) {
            throw new BadRequestException("La cantidad del producto no puede ser negativa.");
        }
        if (producto.getCantidad() != Math.rint(producto.getCantidad())
                || producto.getCantidad() > Integer.MAX_VALUE) {
            throw new BadRequestException("La cantidad del producto debe ser un número entero válido.");
        }
    }

    /**
     * Valida el ID, comprueba la existencia y elimina la fila correspondiente.
     *
     * @param id identificador positivo del producto que se eliminará
     */
    @Override
    public void eliminarProducto(int id) {
        logger.info("Iniciando proceso de eliminación para el producto con ID: {}", id);

        // Validación de parámetro para código 400
        if (id <= 0) {
            logger.warn("Parámetro de ID inválido: {}", id);
            throw new BadRequestException("El ID del producto debe ser un entero positivo mayor a 0.");
        }

        try {
            boolean existe = productoRepository.existsById(id);
            if (!existe) {
                logger.warn("Intento de eliminar producto inexistente con ID: {}", id);
                throw new BadRequestException("No se puede eliminar el producto: No existe ningún producto con el ID " + id + ".");
            }

            int filasAfectadas = productoRepository.deleteById(id);
            if (filasAfectadas > 0) {
                logger.info("Producto con ID {} eliminado exitosamente.", id);
            } else {
                logger.warn("No se pudo eliminar el producto con ID {}, no se afectaron filas.", id);
                throw new BadRequestException("No fue posible eliminar el producto con ID " + id + ".");
            }
        } catch (BadRequestException e) {
            // Se propaga para ser manejada como 400
            throw e;
        } catch (DataAccessException e) {
            logger.error("Error de acceso a datos al eliminar el producto con ID {}: {}", id, e.getMessage(), e);
            throw new RuntimeException("Error en la base de datos al eliminar el producto: " + e.getMostSpecificCause().getMessage(), e);
        } catch (Exception e) {
            logger.error("Error inesperado al eliminar el producto con ID {}: {}", id, e.getMessage(), e);
            throw new RuntimeException("Error inesperado en el servidor al eliminar el producto.", e);
        }
    }
}
