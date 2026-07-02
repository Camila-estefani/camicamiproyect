-- ============================================================
-- TechStore - Script de Base de Datos
-- Motor    : Microsoft SQL Server 2022
-- Autor    : Camila
-- Descripcion: Tienda de productos tecnologicos
-- Tablas   : proveedores, categorias, productos,
--            clientes, ventas, detalle_ventas
-- ============================================================


-- ============================================================
-- 1. CREAR BASE DE DATOS
-- ============================================================
IF NOT EXISTS (SELECT name FROM sys.databases WHERE name = 'techstore_db')
BEGIN
    CREATE DATABASE techstore_db;
    PRINT '>> Base de datos techstore_db creada.';
END
GO

USE techstore_db;
GO


-- ============================================================
-- 2. TABLAS MAESTRAS
-- ============================================================

-- ------------------------------------------------------------
-- 2.1 PROVEEDORES
-- Empresas que suministran los productos a la tienda
-- ------------------------------------------------------------
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name = 'proveedores' AND xtype = 'U')
BEGIN
    CREATE TABLE proveedores (
        id_proveedor          INT           IDENTITY(1,1) NOT NULL,
        ruc                   VARCHAR(20)   NOT NULL,
        razon_social          VARCHAR(150)  NOT NULL,
        telefono              VARCHAR(20)   NULL,
        email                 VARCHAR(100)  NULL,
        direccion             VARCHAR(200)  NULL,
        activo                BIT           NOT NULL DEFAULT 1,
        -- Auditoria
        fecha_creacion        DATETIME2     NOT NULL DEFAULT GETDATE(),
        fecha_actualizacion   DATETIME2     NULL,
        usuario_creacion      VARCHAR(50)   NULL,
        usuario_actualizacion VARCHAR(50)   NULL,

        CONSTRAINT PK_proveedores    PRIMARY KEY (id_proveedor),
        CONSTRAINT UQ_proveedor_ruc  UNIQUE (ruc)
    );
    PRINT '>> Tabla proveedores creada.';
END
GO

-- ------------------------------------------------------------
-- 2.2 CATEGORIAS
-- Clasificacion de los productos (Laptops, Celulares, etc.)
-- ------------------------------------------------------------
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name = 'categorias' AND xtype = 'U')
BEGIN
    CREATE TABLE categorias (
        id_categoria          INT           IDENTITY(1,1) NOT NULL,
        nombre                VARCHAR(100)  NOT NULL,
        descripcion           VARCHAR(255)  NULL,
        activo                BIT           NOT NULL DEFAULT 1,
        -- Auditoria
        fecha_creacion        DATETIME2     NOT NULL DEFAULT GETDATE(),
        fecha_actualizacion   DATETIME2     NULL,
        usuario_creacion      VARCHAR(50)   NULL,
        usuario_actualizacion VARCHAR(50)   NULL,

        CONSTRAINT PK_categorias        PRIMARY KEY (id_categoria),
        CONSTRAINT UQ_categoria_nombre  UNIQUE (nombre)
    );
    PRINT '>> Tabla categorias creada.';
END
GO

-- ------------------------------------------------------------
-- 2.3 CLIENTES
-- Personas que realizan compras en la tienda
-- ------------------------------------------------------------
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name = 'clientes' AND xtype = 'U')
BEGIN
    CREATE TABLE clientes (
        id_cliente            INT           IDENTITY(1,1) NOT NULL,
        tipo_documento        VARCHAR(10)   NOT NULL DEFAULT 'DNI',  -- DNI, RUC, CE
        nro_documento         VARCHAR(20)   NOT NULL,
        nombre                VARCHAR(100)  NOT NULL,
        apellido              VARCHAR(100)  NULL,
        telefono              VARCHAR(20)   NULL,
        email                 VARCHAR(100)  NULL,
        direccion             VARCHAR(200)  NULL,
        activo                BIT           NOT NULL DEFAULT 1,
        -- Auditoria
        fecha_creacion        DATETIME2     NOT NULL DEFAULT GETDATE(),
        fecha_actualizacion   DATETIME2     NULL,
        usuario_creacion      VARCHAR(50)   NULL,
        usuario_actualizacion VARCHAR(50)   NULL,

        CONSTRAINT PK_clientes            PRIMARY KEY (id_cliente),
        CONSTRAINT UQ_cliente_documento   UNIQUE (tipo_documento, nro_documento)
    );
    PRINT '>> Tabla clientes creada.';
END
GO


-- ============================================================
-- 3. TABLAS TRANSACCIONALES
-- ============================================================

-- ------------------------------------------------------------
-- 3.1 PRODUCTOS
-- Catalogo de productos con relacion a categoria y proveedor
-- ------------------------------------------------------------
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name = 'productos' AND xtype = 'U')
BEGIN
    CREATE TABLE productos (
        id_producto           INT             IDENTITY(1,1) NOT NULL,
        codigo                VARCHAR(50)     NOT NULL,
        nombre                VARCHAR(150)    NOT NULL,
        descripcion           VARCHAR(500)    NULL,
        precio_compra         DECIMAL(10,2)   NOT NULL DEFAULT 0,
        precio                DECIMAL(10,2)   NOT NULL,
        stock                 INT             NOT NULL DEFAULT 0,
        stock_minimo          INT             NOT NULL DEFAULT 5,
        id_categoria          INT             NOT NULL,
        id_proveedor          INT             NOT NULL,
        activo                BIT             NOT NULL DEFAULT 1,
        -- Auditoria
        fecha_creacion        DATETIME2       NOT NULL DEFAULT GETDATE(),
        fecha_actualizacion   DATETIME2       NULL,
        usuario_creacion      VARCHAR(50)     NULL,
        usuario_actualizacion VARCHAR(50)     NULL,

        CONSTRAINT PK_productos          PRIMARY KEY (id_producto),
        CONSTRAINT UQ_producto_codigo    UNIQUE (codigo),
        CONSTRAINT FK_producto_categoria FOREIGN KEY (id_categoria)
            REFERENCES categorias (id_categoria),
        CONSTRAINT FK_producto_proveedor FOREIGN KEY (id_proveedor)
            REFERENCES proveedores (id_proveedor),
        CONSTRAINT CHK_precio            CHECK (precio > 0),
        CONSTRAINT CHK_stock             CHECK (stock >= 0)
    );
    PRINT '>> Tabla productos creada.';
END
GO

-- ------------------------------------------------------------
-- 3.2 VENTAS
-- Cabecera de cada venta realizada
-- ------------------------------------------------------------
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name = 'ventas' AND xtype = 'U')
BEGIN
    CREATE TABLE ventas (
        id_venta              INT             IDENTITY(1,1) NOT NULL,
        nro_comprobante       VARCHAR(20)     NOT NULL,
        tipo_comprobante      VARCHAR(20)     NOT NULL DEFAULT 'BOLETA', -- BOLETA, FACTURA
        fecha_venta           DATETIME2       NOT NULL DEFAULT GETDATE(),
        id_cliente            INT             NOT NULL,
        subtotal              DECIMAL(10,2)   NOT NULL DEFAULT 0,
        igv                   DECIMAL(10,2)   NOT NULL DEFAULT 0,
        total                 DECIMAL(10,2)   NOT NULL DEFAULT 0,
        estado                VARCHAR(20)     NOT NULL DEFAULT 'PENDIENTE', -- PENDIENTE, PAGADO, ANULADO
        observacion           VARCHAR(300)    NULL,
        -- Auditoria
        fecha_creacion        DATETIME2       NOT NULL DEFAULT GETDATE(),
        fecha_actualizacion   DATETIME2       NULL,
        usuario_creacion      VARCHAR(50)     NULL,
        usuario_actualizacion VARCHAR(50)     NULL,

        CONSTRAINT PK_ventas              PRIMARY KEY (id_venta),
        CONSTRAINT UQ_venta_comprobante   UNIQUE (nro_comprobante),
        CONSTRAINT FK_venta_cliente       FOREIGN KEY (id_cliente)
            REFERENCES clientes (id_cliente)
    );
    PRINT '>> Tabla ventas creada.';
END
GO

-- ------------------------------------------------------------
-- 3.3 DETALLE_VENTAS
-- Lineas de cada venta (productos vendidos)
-- ------------------------------------------------------------
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name = 'detalle_ventas' AND xtype = 'U')
BEGIN
    CREATE TABLE detalle_ventas (
        id_detalle            INT             IDENTITY(1,1) NOT NULL,
        id_venta              INT             NOT NULL,
        id_producto           INT             NOT NULL,
        cantidad              INT             NOT NULL,
        precio_unitario       DECIMAL(10,2)   NOT NULL,
        descuento             DECIMAL(10,2)   NOT NULL DEFAULT 0,
        subtotal              DECIMAL(10,2)   NOT NULL,
        -- Auditoria
        fecha_creacion        DATETIME2       NOT NULL DEFAULT GETDATE(),
        fecha_actualizacion   DATETIME2       NULL,
        usuario_creacion      VARCHAR(50)     NULL,
        usuario_actualizacion VARCHAR(50)     NULL,

        CONSTRAINT PK_detalle_ventas    PRIMARY KEY (id_detalle),
        CONSTRAINT FK_detalle_venta     FOREIGN KEY (id_venta)
            REFERENCES ventas (id_venta),
        CONSTRAINT FK_detalle_producto  FOREIGN KEY (id_producto)
            REFERENCES productos (id_producto),
        CONSTRAINT CHK_cantidad         CHECK (cantidad > 0),
        CONSTRAINT CHK_precio_unitario  CHECK (precio_unitario > 0)
    );
    PRINT '>> Tabla detalle_ventas creada.';
END
GO


-- ============================================================
-- 4. DATOS DE PRUEBA - TABLAS MAESTRAS
-- ============================================================

-- Proveedores
IF NOT EXISTS (SELECT 1 FROM proveedores)
BEGIN
    INSERT INTO proveedores (ruc, razon_social, telefono, email, activo, fecha_creacion, usuario_creacion)
    VALUES
        ('20100023491', 'Samsung Electronics Peru',   '01-4567890', 'ventas@samsung.pe',    1, GETDATE(), 'admin'),
        ('20503503639', 'Apple Peru SAC',             '01-6543210', 'ventas@apple.pe',       1, GETDATE(), 'admin'),
        ('20415387341', 'Lenovo Peru Distribuidora',  '01-3214567', 'ventas@lenovo.pe',      1, GETDATE(), 'admin'),
        ('20601234567', 'Logitech Distribuidora SA',  '01-7891234', 'ventas@logitech.pe',    1, GETDATE(), 'admin'),
        ('20509876543', 'Kingston Technology Peru',   '01-9874563', 'ventas@kingston.pe',    1, GETDATE(), 'admin');
    PRINT '>> Proveedores insertados.';
END
GO

-- Categorias
IF NOT EXISTS (SELECT 1 FROM categorias)
BEGIN
    INSERT INTO categorias (nombre, descripcion, activo, fecha_creacion, usuario_creacion)
    VALUES
        ('Laptops',        'Computadoras portatiles y ultrabooks',     1, GETDATE(), 'admin'),
        ('Celulares',      'Smartphones y telefonos moviles',          1, GETDATE(), 'admin'),
        ('Perifericos',    'Teclados, mouse, monitores y webcams',     1, GETDATE(), 'admin'),
        ('Almacenamiento', 'SSD, HDD, USB y tarjetas de memoria',     1, GETDATE(), 'admin'),
        ('Audio',          'Audifonos, parlantes y micrófonos',        1, GETDATE(), 'admin'),
        ('Accesorios',     'Cargadores, cables, fundas y adaptadores', 1, GETDATE(), 'admin');
    PRINT '>> Categorias insertadas.';
END
GO

-- Clientes
IF NOT EXISTS (SELECT 1 FROM clientes)
BEGIN
    INSERT INTO clientes (tipo_documento, nro_documento, nombre, apellido, telefono, email, activo, fecha_creacion, usuario_creacion)
    VALUES
        ('DNI', '72345678', 'Ana',    'Torres',    '987654321', 'ana.torres@gmail.com',    1, GETDATE(), 'admin'),
        ('DNI', '65432198', 'Carlos', 'Quispe',    '976543210', 'carlos.q@gmail.com',      1, GETDATE(), 'admin'),
        ('RUC', '20601111111', 'Tech Solutions SAC', NULL,  '01-4561234', 'compras@techsol.pe', 1, GETDATE(), 'admin'),
        ('DNI', '48765432', 'Maria',  'Fernandez', '965432109', 'maria.f@hotmail.com',     1, GETDATE(), 'admin'),
        ('CE',  'CE001234', 'John',   'Smith',     '954321098', 'john.smith@email.com',    1, GETDATE(), 'admin');
    PRINT '>> Clientes insertados.';
END
GO


-- ============================================================
-- 5. DATOS DE PRUEBA - TABLAS TRANSACCIONALES
-- ============================================================

-- Productos
IF NOT EXISTS (SELECT 1 FROM productos)
BEGIN
    INSERT INTO productos (codigo, nombre, descripcion, precio_compra, precio, stock, stock_minimo, id_categoria, id_proveedor, fecha_creacion, usuario_creacion)
    VALUES
        -- Laptops (categoria 1, proveedor 3 Lenovo)
        ('LAP-001', 'Laptop Lenovo IdeaPad 3',     'Intel Core i5, 8GB RAM, 512GB SSD',     1800.00, 2499.00,  10, 3, 1, 3, GETDATE(), 'admin'),
        ('LAP-002', 'Laptop Apple MacBook Air M2',  'Chip M2, 8GB RAM, 256GB SSD, 13"',     3200.00, 4299.00,   5, 2, 1, 2, GETDATE(), 'admin'),
        -- Celulares (categoria 2, proveedor 1 Samsung / 2 Apple)
        ('CEL-001', 'Samsung Galaxy A55',           'Pantalla 6.6" 128GB 50MP',              900.00, 1299.00,  20, 5, 2, 1, GETDATE(), 'admin'),
        ('CEL-002', 'iPhone 15',                    '128GB, chip A16, camara 48MP',          2500.00, 3499.00,   8, 2, 2, 2, GETDATE(), 'admin'),
        -- Perifericos (categoria 3, proveedor 4 Logitech)
        ('PER-001', 'Mouse Logitech MX Master 3',   'Inalambrico, 7 botones, USB-C',          180.00,  289.00,  30, 8, 3, 4, GETDATE(), 'admin'),
        ('PER-002', 'Teclado Logitech MX Keys',     'Inalambrico, retroiluminado, USB-C',     220.00,  349.00,  25, 8, 3, 4, GETDATE(), 'admin'),
        ('PER-003', 'Monitor LG 24" Full HD',        'IPS, 75Hz, HDMI, DisplayPort',          450.00,  699.00,  12, 4, 3, 4, GETDATE(), 'admin'),
        -- Almacenamiento (categoria 4, proveedor 5 Kingston)
        ('ALM-001', 'SSD Kingston 1TB NV2',         'M.2 NVMe PCIe 4.0, 3500MB/s',           230.00,  349.00,  40, 10, 4, 5, GETDATE(), 'admin'),
        ('ALM-002', 'Memoria USB Kingston 128GB',   'USB 3.2 Gen 1, lectura 100MB/s',          35.00,   59.00, 100, 20, 4, 5, GETDATE(), 'admin'),
        -- Audio (categoria 5, proveedor 1 Samsung)
        ('AUD-001', 'Audifonos Sony WH-1000XM5',    'Noise Cancelling, Bluetooth 5.2',        700.00, 1099.00,  15, 4, 5, 1, GETDATE(), 'admin'),
        -- Accesorios (categoria 6, proveedor 2 Apple)
        ('ACC-001', 'Cargador Apple MagSafe 20W',   'USB-C, carga rapida iPhone',              80.00,  149.00,  50, 10, 6, 2, GETDATE(), 'admin'),
        ('ACC-002', 'Cable USB-C a USB-C 2m',       'Trenzado, carga 100W',                    15.00,   29.00,  80, 15, 6, 4, GETDATE(), 'admin');
    PRINT '>> Productos insertados.';
END
GO

-- Ventas
IF NOT EXISTS (SELECT 1 FROM ventas)
BEGIN
    INSERT INTO ventas (nro_comprobante, tipo_comprobante, fecha_venta, id_cliente, subtotal, igv, total, estado, usuario_creacion, fecha_creacion)
    VALUES
        ('B001-00001', 'BOLETA',  GETDATE(), 1, 1270.34, 228.66, 1499.00, 'PAGADO',   'admin', GETDATE()),
        ('B001-00002', 'BOLETA',  GETDATE(), 2,  244.07,  43.93,  288.00, 'PAGADO',   'admin', GETDATE()),
        ('F001-00001', 'FACTURA', GETDATE(), 3, 3813.56, 686.44, 4500.00, 'PAGADO',   'admin', GETDATE()),
        ('B001-00003', 'BOLETA',  GETDATE(), 4,  296.61,  53.39,  350.00, 'PENDIENTE','admin', GETDATE()),
        ('B001-00004', 'BOLETA',  GETDATE(), 5,  930.51, 167.49, 1098.00, 'PAGADO',   'admin', GETDATE());
    PRINT '>> Ventas insertadas.';
END
GO

-- Detalle de ventas
IF NOT EXISTS (SELECT 1 FROM detalle_ventas)
BEGIN
    INSERT INTO detalle_ventas (id_venta, id_producto, cantidad, precio_unitario, descuento, subtotal, fecha_creacion, usuario_creacion)
    VALUES
        -- Venta 1: 1 Samsung Galaxy + 1 Mouse Logitech
        (1, 3, 1, 1299.00, 100.00, 1199.00, GETDATE(), 'admin'),
        (1, 5, 1,  289.00,   0.00,  289.00, GETDATE(), 'admin'),
        -- Venta 2: 2 USB Kingston
        (2, 9, 2,   59.00,   0.00,  118.00, GETDATE(), 'admin'),
        -- Venta 3: 1 MacBook Air + 1 MagSafe
        (3, 2, 1, 4299.00,   0.00, 4299.00, GETDATE(), 'admin'),
        (3, 11,1,  149.00,   0.00,  149.00, GETDATE(), 'admin'),
        -- Venta 4: 1 Teclado Logitech
        (4, 6, 1,  349.00,   0.00,  349.00, GETDATE(), 'admin'),
        -- Venta 5: 1 Sony WH-1000XM5
        (5, 10,1, 1099.00,   0.00, 1099.00, GETDATE(), 'admin');
    PRINT '>> Detalle de ventas insertado.';
END
GO


-- ============================================================
-- 6. PROCEDIMIENTO ALMACENADO
-- Reporte de ventas por rango de fechas con totales
-- Uso: EXEC sp_ReporteVentas @fechaInicio = '2026-01-01', @fechaFin = '2026-12-31'
-- ============================================================
CREATE OR ALTER PROCEDURE sp_ReporteVentas
    @fechaInicio DATETIME2 = NULL,
    @fechaFin    DATETIME2 = NULL
AS
BEGIN
    SET NOCOUNT ON;

    -- Si no se pasan fechas, usa el mes actual
    IF @fechaInicio IS NULL SET @fechaInicio = DATEFROMPARTS(YEAR(GETDATE()), MONTH(GETDATE()), 1);
    IF @fechaFin    IS NULL SET @fechaFin    = GETDATE();

    SELECT
        v.nro_comprobante,
        v.tipo_comprobante,
        CONVERT(VARCHAR(10), v.fecha_venta, 103) AS fecha_venta,
        c.nombre + ISNULL(' ' + c.apellido, '')  AS cliente,
        c.nro_documento,
        COUNT(dv.id_detalle)   AS cantidad_items,
        v.subtotal,
        v.igv,
        v.total,
        v.estado
    FROM ventas v
    INNER JOIN clientes c        ON v.id_cliente = c.id_cliente
    INNER JOIN detalle_ventas dv ON v.id_venta   = dv.id_venta
    WHERE v.fecha_venta BETWEEN @fechaInicio AND @fechaFin
    GROUP BY
        v.nro_comprobante, v.tipo_comprobante, v.fecha_venta,
        c.nombre, c.apellido, c.nro_documento,
        v.subtotal, v.igv, v.total, v.estado
    ORDER BY v.fecha_venta DESC;
END
GO

PRINT '>> Script techstore_db.sql ejecutado correctamente.';
GO
