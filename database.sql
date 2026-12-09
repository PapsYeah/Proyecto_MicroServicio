-- Script SQL de base de datos: database.sql
-- Contiene instrucciones de estructura o datos de la base de datos.
-- ===================================================================
-- Script de Creación de Base de Datos y Tabla de Productos
-- Proyecto: microservicioHSest - api
-- Motor: MySQL 8.x / MariaDB
-- Puerto: 3306 | Usuario: root | Password: (vacío)
-- ===================================================================

-- 1. Creación de la base de datos si no existe
CREATE DATABASE IF NOT EXISTS microservicio_db 
    CHARACTER SET utf8mb4 
    COLLATE utf8mb4_unicode_ci;

USE microservicio_db;

-- 2. Creación de la tabla producto según com.microservicioHSest.api.model.Producto
CREATE TABLE IF NOT EXISTS producto (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT 'Identificador único del producto',
    nombre VARCHAR(150) NOT NULL COMMENT 'Nombre comercial del producto',
    descripcion VARCHAR(255) NULL COMMENT 'Descripción detallada del producto',
    precio DECIMAL(10, 2) NOT NULL COMMENT 'Precio unitario con 2 decimales',
    cantidad DOUBLE NOT NULL COMMENT 'Cantidad disponible en inventario',
    estado BOOLEAN NOT NULL DEFAULT TRUE COMMENT 'Estado del producto (true: activo, false: inactivo)'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Inserción de datos iniciales para pruebas de consulta y paginación
INSERT INTO producto (nombre, descripcion, precio, cantidad, estado) VALUES
('Laptop Gamer Asus ROG', 'Intel Core i7 16GB RAM 512GB SSD RTX 4060', 1250.00, 15.0, TRUE),
('Monitor Samsung 27 Curvo', 'Resolución Full HD 144Hz panel VA', 220.50, 30.0, TRUE),
('Teclado Mecánico RGB', 'Switches Red conexión USB-C inalámbrico', 65.00, 50.0, TRUE),
('Mouse Inalámbrico Logitech', 'Sensor óptico 16000 DPI 6 botones programables', 45.90, 40.0, TRUE),
('Auriculares HyperX Cloud II', 'Sonido envolvente 7.1 micrófono con cancelación de ruido', 89.99, 25.0, TRUE),
('Disco Sólido SSD 1TB Kingston', 'NVMe PCIe 4.0 velocidad hasta 3500MB/s', 75.00, 60.0, TRUE),
('Memoria RAM DDR4 16GB Corsair', 'Frecuencia 3200MHz con disipador térmico', 55.00, 45.0, TRUE),
('Tarjeta Gráfica RTX 4070', '12GB GDDR6X doble ventilador Overclock', 680.00, 10.0, TRUE),
('Silla Ergonómica Oficina', 'Soporte lumbar ajustable reposacabezas y brazos 3D', 180.00, 12.0, TRUE),
('Webcam 1080p 60FPS con Micrófono', 'Autoenfoque corrección de luz baja conexión USB', 52.00, 35.0, TRUE),
('Micrófono Condensador USB', 'Patrón polar cardioide trípode y filtro pop', 70.00, 20.0, FALSE),
('Mousepad XL Extragrande', 'Superficie microtexturizada 900x400x3mm', 18.50, 100.0, TRUE);
