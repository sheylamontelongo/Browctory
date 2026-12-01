CREATE DATABASE ReposteriaPOS;
GO
USE ReposteriaPOS;
GO

-- 1. Usuarios del sistema
CREATE TABLE Usuarios (
    id_usuario INT IDENTITY(1,1) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    rol VARCHAR(20) NOT NULL CHECK (rol IN ('ADMIN', 'VENDEDOR')),
    activo BIT NOT NULL DEFAULT 1
);
GO

-- 2. Categorías (Ej: Pasteles, Mini Cakes, Cupcakes, Brownies, Galletas, Empaques e Insumos)
CREATE TABLE Categorias (
    id_categoria INT IDENTITY(1,1) PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL,
    descripcion VARCHAR(200),
    activo BIT NOT NULL DEFAULT 1
);
GO

-- 3. Subcategorías (Ej: Red Velvet, Chocolate, Vainilla, Estilo New York, Velvetinas, Cajas/Bolsas)
CREATE TABLE Subcategorias (
    id_subcategoria INT IDENTITY(1,1) PRIMARY KEY,
    id_categoria INT NOT NULL,
    nombre VARCHAR(80) NOT NULL,
    descripcion VARCHAR(200),
    activo BIT NOT NULL DEFAULT 1,
    CONSTRAINT FK_Subcategorias_Categorias FOREIGN KEY (id_categoria) REFERENCES Categorias(id_categoria)
);
GO

-- 4. Productos (Incluye postres de temporada y empaques/insumos con stock mínimo)
CREATE TABLE Productos (
    id_producto INT IDENTITY(1,1) PRIMARY KEY,
    codigo VARCHAR(30) NOT NULL UNIQUE,
    id_subcategoria INT NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    descripcion VARCHAR(300),
    precio_venta DECIMAL(10,2) NOT NULL,
    costo_produccion DECIMAL(10,2) NOT NULL,
    stock_actual INT NOT NULL DEFAULT 0,
    stock_minimo INT NOT NULL DEFAULT 5,
    es_temporada BIT NOT NULL DEFAULT 1,
    ruta_imagen VARCHAR(255) NOT NULL,
    activo BIT NOT NULL DEFAULT 1, -- 1 = Activo, 0 = Baja lógica
    CONSTRAINT FK_Productos_Subcategorias FOREIGN KEY (id_subcategoria) REFERENCES Subcategorias(id_subcategoria)
);
GO

-- 5. Movimientos de Inventario (Entradas por ofertas/compras, Salidas, Ajustes, Ventas, Devoluciones)
CREATE TABLE MovimientosInventario (
    id_movimiento INT IDENTITY(1,1) PRIMARY KEY,
    id_producto INT NOT NULL,
    id_usuario INT NOT NULL,
    tipo_movimiento VARCHAR(20) NOT NULL CHECK (tipo_movimiento IN ('ENTRADA', 'SALIDA', 'AJUSTE', 'VENTA', 'DEVOLUCION')),
    cantidad INT NOT NULL,
    motivo VARCHAR(250),
    fecha_movimiento DATETIME NOT NULL DEFAULT GETDATE(),
    CONSTRAINT FK_Movimientos_Productos FOREIGN KEY (id_producto) REFERENCES Productos(id_producto),
    CONSTRAINT FK_Movimientos_Usuarios FOREIGN KEY (id_usuario) REFERENCES Usuarios(id_usuario)
);
GO

-- 6. Ventas (Soporta pedidos por redes sociales: fecha entrega, dirección, especificaciones y anticipo)
CREATE TABLE Ventas (
    id_venta INT IDENTITY(1,1) PRIMARY KEY,
    folio VARCHAR(20) NOT NULL UNIQUE,
    id_usuario INT NOT NULL,
    cliente_nombre VARCHAR(100) NOT NULL DEFAULT 'Público General',
    direccion_entrega VARCHAR(250) NULL,
    fecha_entrega DATETIME NULL,
    especificaciones VARCHAR(300) NULL, -- Sabor, relleno, toppings extra, dedicatoria
    subtotal DECIMAL(10,2) NOT NULL,
    impuestos DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    descuento DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    total DECIMAL(10,2) NOT NULL,
    anticipo DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    saldo_pendiente AS (total - anticipo),
    estado VARCHAR(20) NOT NULL DEFAULT 'COMPLETADA' CHECK (estado IN ('COMPLETADA', 'PENDIENTE_ENTREGA', 'DEVUELTA_PARCIAL', 'DEVUELTA_TOTAL')),
    fecha_venta DATETIME NOT NULL DEFAULT GETDATE(),
    CONSTRAINT FK_Ventas_Usuarios FOREIGN KEY (id_usuario) REFERENCES Usuarios(id_usuario)
);
GO

CREATE TABLE DetalleVentas (
    id_detalle INT IDENTITY(1,1) PRIMARY KEY,
    id_venta INT NOT NULL,
    id_producto INT NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    subtotal_linea DECIMAL(10,2) NOT NULL,
    CONSTRAINT FK_DetalleVentas_Ventas FOREIGN KEY (id_venta) REFERENCES Ventas(id_venta),
    CONSTRAINT FK_DetalleVentas_Productos FOREIGN KEY (id_producto) REFERENCES Productos(id_producto)
);
GO

-- 7. Devoluciones / Cancelaciones (Refleja la política real: retención de anticipo o reintegro de piezas/merma)
CREATE TABLE Devoluciones (
    id_devolucion INT IDENTITY(1,1) PRIMARY KEY,
    id_venta INT NOT NULL,
    id_usuario INT NOT NULL,
    tipo VARCHAR(15) NOT NULL CHECK (tipo IN ('PARCIAL', 'TOTAL')),
    motivo VARCHAR(255) NOT NULL,
    monto_devuelto DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    anticipo_retenido DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    fecha_devolucion DATETIME NOT NULL DEFAULT GETDATE(),
    CONSTRAINT FK_Devoluciones_Ventas FOREIGN KEY (id_venta) REFERENCES Ventas(id_venta),
    CONSTRAINT FK_Devoluciones_Usuarios FOREIGN KEY (id_usuario) REFERENCES Usuarios(id_usuario)
);
GO

CREATE TABLE DetalleDevoluciones (
    id_detalle_dev INT IDENTITY(1,1) PRIMARY KEY,
    id_devolucion INT NOT NULL,
    id_producto INT NOT NULL,
    cantidad_devuelta INT NOT NULL,
    monto_linea DECIMAL(10,2) NOT NULL,
    reingresa_stock BIT NOT NULL DEFAULT 1, -- 1 = Reingresa para venta directa/oferta, 0 = Merma perdida
    CONSTRAINT FK_DetalleDev_Devoluciones FOREIGN KEY (id_devolucion) REFERENCES Devoluciones(id_devolucion),
    CONSTRAINT FK_DetalleDev_Productos FOREIGN KEY (id_producto) REFERENCES Productos(id_producto)
);
GO

-- Datos iniciales de prueba
INSERT INTO Usuarios (nombre, username, password_hash, rol) VALUES ('Administradora Repostería', 'admin', 'admin123', 'ADMIN');

INSERT INTO Categorias (nombre, descripcion) VALUES 
('Pasteles', 'Pasteles de 10 a 12 personas'),
('Mini Cakes', 'Pasteles de 6 a 8 porciones'),
('Cupcakes', 'Paquetes de cupcakes de temporada'),
('Brownies', 'Paquetes de brownies con toppings'),
('Galletas', 'Galletas Velvetinas y Estilo New York'),
('Empaques e Insumos', 'Cajas, bases y bolsas para entrega');
GO