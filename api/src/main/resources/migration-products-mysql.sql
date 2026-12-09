-- Migración no idempotente: ejecutar una sola vez en MySQL Workbench sobre `products`.
-- Preserva los IDs actuales y habilita la generación automática de los siguientes.
ALTER TABLE products
    MODIFY COLUMN id INT NOT NULL AUTO_INCREMENT,
    -- La API necesita este indicador para crear, listar y actualizar productos.
    ADD COLUMN estado BOOLEAN NOT NULL DEFAULT TRUE;
