/* =====================================================================
   BrasaOrder - Pollería Shaddai (San Martín de Porres, Lima)
   Script T-SQL para Microsoft SQL Server
   Crea la base de datos BD_BrasaOrder, tablas, restricciones y datos de prueba.
   AVISO: al re-ejecutarlo se eliminan y recrean las tablas del proyecto.
   ===================================================================== */

IF DB_ID(N'BD_BrasaOrder') IS NULL
    CREATE DATABASE BD_BrasaOrder;
GO

USE BD_BrasaOrder;
GO

/* ---------- Limpieza (orden inverso por llaves foráneas) ---------- */
IF OBJECT_ID(N'dbo.DetallePedidos', N'U') IS NOT NULL DROP TABLE dbo.DetallePedidos;
IF OBJECT_ID(N'dbo.Pedidos', N'U') IS NOT NULL DROP TABLE dbo.Pedidos;
IF OBJECT_ID(N'dbo.Productos', N'U') IS NOT NULL DROP TABLE dbo.Productos;
GO

/* ---------- Tabla: Productos ---------- */
CREATE TABLE dbo.Productos (
    id_producto INT IDENTITY(1,1) NOT NULL,
    nombre      NVARCHAR(100)     NOT NULL,
    categoria   NVARCHAR(20)      NOT NULL,
    precio      DECIMAL(10,2)     NOT NULL,
    activo      BIT               NOT NULL CONSTRAINT DF_Productos_activo DEFAULT (1),
    CONSTRAINT PK_Productos PRIMARY KEY (id_producto),
    CONSTRAINT UQ_Productos_nombre UNIQUE (nombre),
    CONSTRAINT CK_Productos_categoria CHECK (categoria IN (N'POLLOS', N'PARRILLAS', N'BEBIDAS_EXTRAS')),
    CONSTRAINT CK_Productos_precio CHECK (precio > 0)
);
GO

/* ---------- Tabla: Pedidos ---------- */
CREATE TABLE dbo.Pedidos (
    id_pedido     INT IDENTITY(1,1) NOT NULL,
    fecha_hora    DATETIME2(0)      NOT NULL CONSTRAINT DF_Pedidos_fecha DEFAULT (SYSDATETIME()),
    estado        NVARCHAR(20)      NOT NULL CONSTRAINT DF_Pedidos_estado DEFAULT (N'PREPARACION'),
    observaciones NVARCHAR(500)     NOT NULL CONSTRAINT DF_Pedidos_obs DEFAULT (N''),
    subtotal      DECIMAL(10,2)     NOT NULL CONSTRAINT DF_Pedidos_subtotal DEFAULT (0),
    igv           DECIMAL(10,2)     NOT NULL CONSTRAINT DF_Pedidos_igv DEFAULT (0),
    total         DECIMAL(10,2)     NOT NULL CONSTRAINT DF_Pedidos_total DEFAULT (0),
    CONSTRAINT PK_Pedidos PRIMARY KEY (id_pedido),
    CONSTRAINT CK_Pedidos_estado CHECK (estado IN (N'PREPARACION', N'LISTO', N'ENTREGADO')),
    CONSTRAINT CK_Pedidos_montos CHECK (subtotal >= 0 AND igv >= 0 AND total >= 0)
);
GO

CREATE INDEX IX_Pedidos_estado_fecha ON dbo.Pedidos (estado, fecha_hora);
CREATE INDEX IX_Pedidos_fecha ON dbo.Pedidos (fecha_hora);
GO

/* ---------- Tabla: DetallePedidos ---------- */
CREATE TABLE dbo.DetallePedidos (
    id_detalle      INT IDENTITY(1,1) NOT NULL,
    id_pedido       INT               NOT NULL,
    id_producto     INT               NOT NULL,
    cantidad        INT               NOT NULL,
    precio_unitario DECIMAL(10,2)     NOT NULL,
    CONSTRAINT PK_DetallePedidos PRIMARY KEY (id_detalle),
    CONSTRAINT FK_Detalle_Pedido FOREIGN KEY (id_pedido)
        REFERENCES dbo.Pedidos (id_pedido) ON DELETE CASCADE,
    CONSTRAINT FK_Detalle_Producto FOREIGN KEY (id_producto)
        REFERENCES dbo.Productos (id_producto),
    CONSTRAINT CK_Detalle_cantidad CHECK (cantidad > 0),
    CONSTRAINT CK_Detalle_precio CHECK (precio_unitario > 0)
);
GO

CREATE INDEX IX_Detalle_pedido ON dbo.DetallePedidos (id_pedido);
CREATE INDEX IX_Detalle_producto ON dbo.DetallePedidos (id_producto);
GO

/* =====================================================================
   SEED DATA - Menú
   (los precios son base, sin IGV; la aplicación suma el 18% de IGV)
   ===================================================================== */
INSERT INTO dbo.Productos (nombre, categoria, precio, activo) VALUES
-- Pollos a la Brasa (incluyen papas fritas y ensalada)
(N'1/4 Pollo a la Brasa',            N'POLLOS',         16.00, 1),
(N'1/2 Pollo a la Brasa',            N'POLLOS',         30.00, 1),
(N'1 Pollo Entero a la Brasa',       N'POLLOS',         58.00, 1),
-- Parrillas
(N'Pollo a la Plancha',              N'PARRILLAS',      22.00, 1),
(N'Anticuchos',                      N'PARRILLAS',      20.00, 1),
(N'Chorizo a la Parrilla',           N'PARRILLAS',      15.00, 1),
(N'Carne a la Parrilla',             N'PARRILLAS',      25.00, 1),
-- Bebidas y extras
(N'Chicha Morada 1L',                N'BEBIDAS_EXTRAS', 10.00, 1),
(N'Inca Kola 500 ml',                N'BEBIDAS_EXTRAS',  4.00, 1),
(N'Coca-Cola 500 ml',                N'BEBIDAS_EXTRAS',  4.00, 1),
(N'Inca Kola 1.5 L',                 N'BEBIDAS_EXTRAS',  9.00, 1),
(N'Coca-Cola 1.5 L',                 N'BEBIDAS_EXTRAS',  9.00, 1),
(N'Porción Extra de Papas',          N'BEBIDAS_EXTRAS',  8.00, 1),
(N'Porción Extra de Ensalada',       N'BEBIDAS_EXTRAS',  5.00, 1),
-- Producto inactivo (para probar el filtro de activos; no aparece en caja)
(N'Mostrito Familiar (descontinuado)', N'POLLOS',       70.00, 0);
GO

/* =====================================================================
   SEED DATA - Pedidos históricos (para probar el Dashboard)
   y pedidos activos (para probar la pantalla de cocina)
   ===================================================================== */
DECLARE @id INT;

-- Pedido 1: hoy, entregado
INSERT INTO dbo.Pedidos (fecha_hora, estado, observaciones) VALUES (DATEADD(HOUR, -3, SYSDATETIME()), N'ENTREGADO', N'');
SET @id = SCOPE_IDENTITY();
INSERT INTO dbo.DetallePedidos (id_pedido, id_producto, cantidad, precio_unitario)
SELECT @id, id_producto, v.cant, precio FROM dbo.Productos p JOIN (VALUES
    (N'1/4 Pollo a la Brasa', 2), (N'Inca Kola 500 ml', 2)) AS v(nombre, cant) ON v.nombre = p.nombre;

-- Pedido 2: hoy, entregado
INSERT INTO dbo.Pedidos (fecha_hora, estado, observaciones) VALUES (DATEADD(HOUR, -2, SYSDATETIME()), N'ENTREGADO', N'Sin ensalada');
SET @id = SCOPE_IDENTITY();
INSERT INTO dbo.DetallePedidos (id_pedido, id_producto, cantidad, precio_unitario)
SELECT @id, id_producto, v.cant, precio FROM dbo.Productos p JOIN (VALUES
    (N'1 Pollo Entero a la Brasa', 1), (N'Chicha Morada 1L', 1), (N'Porción Extra de Papas', 1)) AS v(nombre, cant) ON v.nombre = p.nombre;

-- Pedido 3: hace 2 días, entregado
INSERT INTO dbo.Pedidos (fecha_hora, estado, observaciones) VALUES (DATEADD(DAY, -2, SYSDATETIME()), N'ENTREGADO', N'');
SET @id = SCOPE_IDENTITY();
INSERT INTO dbo.DetallePedidos (id_pedido, id_producto, cantidad, precio_unitario)
SELECT @id, id_producto, v.cant, precio FROM dbo.Productos p JOIN (VALUES
    (N'1/2 Pollo a la Brasa', 3), (N'Coca-Cola 1.5 L', 1), (N'Anticuchos', 2)) AS v(nombre, cant) ON v.nombre = p.nombre;

-- Pedido 4: hace 4 días, entregado
INSERT INTO dbo.Pedidos (fecha_hora, estado, observaciones) VALUES (DATEADD(DAY, -4, SYSDATETIME()), N'ENTREGADO', N'Ají aparte');
SET @id = SCOPE_IDENTITY();
INSERT INTO dbo.DetallePedidos (id_pedido, id_producto, cantidad, precio_unitario)
SELECT @id, id_producto, v.cant, precio FROM dbo.Productos p JOIN (VALUES
    (N'1/4 Pollo a la Brasa', 4), (N'Chorizo a la Parrilla', 2), (N'Inca Kola 1.5 L', 1)) AS v(nombre, cant) ON v.nombre = p.nombre;

-- Pedido 5: hace 6 días, entregado
INSERT INTO dbo.Pedidos (fecha_hora, estado, observaciones) VALUES (DATEADD(DAY, -6, SYSDATETIME()), N'ENTREGADO', N'');
SET @id = SCOPE_IDENTITY();
INSERT INTO dbo.DetallePedidos (id_pedido, id_producto, cantidad, precio_unitario)
SELECT @id, id_producto, v.cant, precio FROM dbo.Productos p JOIN (VALUES
    (N'Carne a la Parrilla', 2), (N'Pollo a la Plancha', 1), (N'Chicha Morada 1L', 2)) AS v(nombre, cant) ON v.nombre = p.nombre;

-- Pedido 6: hace 12 días, entregado
INSERT INTO dbo.Pedidos (fecha_hora, estado, observaciones) VALUES (DATEADD(DAY, -12, SYSDATETIME()), N'ENTREGADO', N'');
SET @id = SCOPE_IDENTITY();
INSERT INTO dbo.DetallePedidos (id_pedido, id_producto, cantidad, precio_unitario)
SELECT @id, id_producto, v.cant, precio FROM dbo.Productos p JOIN (VALUES
    (N'1 Pollo Entero a la Brasa', 2), (N'Coca-Cola 500 ml', 3), (N'Porción Extra de Ensalada', 1)) AS v(nombre, cant) ON v.nombre = p.nombre;

-- Pedido 7: activo, en preparación (aparece en cocina)
INSERT INTO dbo.Pedidos (fecha_hora, estado, observaciones) VALUES (DATEADD(MINUTE, -8, SYSDATETIME()), N'PREPARACION', N'Para llevar');
SET @id = SCOPE_IDENTITY();
INSERT INTO dbo.DetallePedidos (id_pedido, id_producto, cantidad, precio_unitario)
SELECT @id, id_producto, v.cant, precio FROM dbo.Productos p JOIN (VALUES
    (N'1/2 Pollo a la Brasa', 1), (N'Inca Kola 500 ml', 1)) AS v(nombre, cant) ON v.nombre = p.nombre;

-- Pedido 8: activo, en preparación
INSERT INTO dbo.Pedidos (fecha_hora, estado, observaciones) VALUES (DATEADD(MINUTE, -4, SYSDATETIME()), N'PREPARACION', N'');
SET @id = SCOPE_IDENTITY();
INSERT INTO dbo.DetallePedidos (id_pedido, id_producto, cantidad, precio_unitario)
SELECT @id, id_producto, v.cant, precio FROM dbo.Productos p JOIN (VALUES
    (N'1/4 Pollo a la Brasa', 2), (N'Anticuchos', 1), (N'Chicha Morada 1L', 1)) AS v(nombre, cant) ON v.nombre = p.nombre;

-- Pedido 9: activo, listo para entregar
INSERT INTO dbo.Pedidos (fecha_hora, estado, observaciones) VALUES (DATEADD(MINUTE, -15, SYSDATETIME()), N'LISTO', N'Sin ají');
SET @id = SCOPE_IDENTITY();
INSERT INTO dbo.DetallePedidos (id_pedido, id_producto, cantidad, precio_unitario)
SELECT @id, id_producto, v.cant, precio FROM dbo.Productos p JOIN (VALUES
    (N'1 Pollo Entero a la Brasa', 1), (N'Coca-Cola 1.5 L', 1)) AS v(nombre, cant) ON v.nombre = p.nombre;
GO

/* ---------- Cálculo de Subtotal, IGV (18%) y Total de los pedidos de prueba ---------- */
UPDATE p
SET subtotal = s.suma
FROM dbo.Pedidos p
JOIN (SELECT id_pedido, SUM(cantidad * precio_unitario) AS suma
      FROM dbo.DetallePedidos GROUP BY id_pedido) s ON s.id_pedido = p.id_pedido;

UPDATE dbo.Pedidos
SET igv = ROUND(subtotal * 0.18, 2);

UPDATE dbo.Pedidos
SET total = subtotal + igv;
GO

/* ---------- Verificación rápida ---------- */
SELECT categoria, COUNT(*) AS productos_activos FROM dbo.Productos WHERE activo = 1 GROUP BY categoria;
SELECT estado, COUNT(*) AS pedidos FROM dbo.Pedidos GROUP BY estado;
GO
