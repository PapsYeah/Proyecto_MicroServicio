package com.microservicioHSest.api.service;

import com.microservicioHSest.api.exception.BadRequestException;
import com.microservicioHSest.api.model.Producto;
import com.microservicioHSest.api.repository.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;

/** Pruebas unitarias de las reglas de negocio del servicio de productos. */
class ProductoServiceImplTest {

    /** Rechaza cantidades fraccionarias antes de intentar acceder al repositorio. */
    @Test
    void crearProductoRechazaStockFraccionario() {
        ProductoRepository repository = Mockito.mock(ProductoRepository.class);
        ProductoServiceImpl service = new ProductoServiceImpl(repository);
        Producto producto = new Producto(0, "Producto", "Descripción", 10.0, 1.5, true);

        assertThrows(BadRequestException.class, () -> service.crearProducto(producto));
        verifyNoInteractions(repository);
    }
}
