package com.microservicioHSest.api.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;

/**
 * Modelo del producto intercambiado por la API. Jackson usa estos campos para
 * mapear las propiedades JSON en español a los valores persistidos en MySQL.
 */
public class Producto {
    /** Identificador autogenerado por la base de datos. */
    private int id;
    /** Nombre visible del producto; es obligatorio para guardar. */
    private String nombre;
    /** Descripción opcional del producto. */
    private String descripcion;
    /** Precio unitario, que no puede ser negativo. */
    private double precio;
    /** Unidades disponibles; la lógica de negocio exige un entero no negativo. */
    private double cantidad;
    /** Indica si el producto está activo en el catálogo. */
    private boolean estado;

    /** Constructor vacío requerido por Jackson al leer cuerpos JSON. */
    @JsonCreator
    public Producto() {
    }

    /** Crea un producto con todos sus campos, útil para mapear filas y pruebas. */
    public Producto(int id, String nombre, String descripcion, double precio, double cantidad, boolean estado) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.cantidad = cantidad;
        this.estado = estado;
    }

    /** Devuelve el identificador de base de datos. */
    public int getId() {
        return id;
    }

    /** Establece el identificador; un {@code null} JSON se ignora en lugar de fallar. */
    @JsonSetter(nulls = Nulls.SKIP)
    public void setId(int id) {
        this.id = id;
    }

    /** Devuelve el nombre del producto. */
    public String getNombre() {
        return nombre;
    }

    /** Actualiza el nombre recibido desde la API. */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /** Devuelve la descripción opcional. */
    public String getDescripcion() {
        return descripcion;
    }

    /** Actualiza la descripción opcional. */
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    /** Devuelve el precio unitario. */
    public double getPrecio() {
        return precio;
    }

    /** Actualiza el precio; un {@code null} JSON deja el valor actual sin cambios. */
    @JsonSetter(nulls = Nulls.SKIP)
    public void setPrecio(double precio) {
        this.precio = precio;
    }

    /** Devuelve la cantidad disponible. */
    public double getCantidad() {
        return cantidad;
    }

    /** Actualiza la cantidad; un {@code null} JSON no reemplaza el valor existente. */
    @JsonSetter(nulls = Nulls.SKIP)
    public void setCantidad(double cantidad) {
        this.cantidad = cantidad;
    }

    /** Devuelve si el producto está activo. */
    public boolean isEstado() {
        return estado;
    }

    /** Actualiza el estado; un {@code null} JSON conserva el valor actual. */
    @JsonSetter(nulls = Nulls.SKIP)
    public void setEstado(boolean estado) {
        this.estado = estado;
    }

    /**
     * Devuelve una representación legible usada principalmente en registros y depuración.
     */
    @Override
    public String toString() {
        return "Producto{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", descripcion='" + descripcion + '\'' +
                ", precio=" + precio +
                ", cantidad=" + cantidad +
                ", estado=" + estado +
                '}';
    }
}
