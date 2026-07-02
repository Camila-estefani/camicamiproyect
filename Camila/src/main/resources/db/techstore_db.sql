-- ============================================================
-- Sistema de Matrículas Universitarias
-- Motor    : Microsoft SQL Server 2022
-- Caso     : Gestión de matrículas, carreras, cursos y promotores
-- Tablas   : promotores, carreras, profesores, cursos,
--            estudiantes, matriculas, detalle_matriculas
-- ============================================================


-- ============================================================
-- 1. CREAR BASE DE DATOS
-- ============================================================
IF NOT EXISTS (SELECT name FROM sys.databases WHERE name = 'matriculas_db')
BEGIN
    CREATE DATABASE matriculas_db;
    PRINT '>> Base de datos matriculas_db creada.';
END
GO

USE matriculas_db;
GO


-- ============================================================
-- 2. TABLAS MAESTRAS
-- ============================================================

-- ------------------------------------------------------------
-- 2.1 PROMOTORES (vendedores / sede física)
-- Toda matrícula debe estar amarrada a un promotor
-- ------------------------------------------------------------
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name = 'promotores' AND xtype = 'U')
BEGIN
    CREATE TABLE promotores (
        id_promotor           INT           IDENTITY(1,1) NOT NULL,
        codigo                VARCHAR(20)   NOT NULL,
        nombres               VARCHAR(100)  NOT NULL,
        apellidos             VARCHAR(100)  NOT NULL,
        sede                  VARCHAR(100)  NOT NULL,
        telefono              VARCHAR(20)   NULL,
        email                 VARCHAR(100)  NULL,
        activo                BIT           NOT NULL DEFAULT 1,
        -- Auditoría
        fecha_creacion        DATETIME2     NOT NULL DEFAULT GETDATE(),
        fecha_actualizacion   DATETIME2     NULL,
        usuario_creacion      VARCHAR(50)   NULL,
        usuario_actualizacion VARCHAR(50)   NULL,

        CONSTRAINT PK_promotores         PRIMARY KEY (id_promotor),
        CONSTRAINT UQ_promotor_codigo    UNIQUE (codigo)
    );
    PRINT '>> Tabla promotores creada.';
END
GO

-- ------------------------------------------------------------
-- 2.2 CARRERAS
-- ------------------------------------------------------------
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name = 'carreras' AND xtype = 'U')
BEGIN
    CREATE TABLE carreras (
        id_carrera            INT           IDENTITY(1,1) NOT NULL,
        codigo                VARCHAR(20)   NOT NULL,
        nombre                VARCHAR(150)  NOT NULL,
        descripcion           VARCHAR(255)  NULL,
        duracion_ciclos       INT           NOT NULL DEFAULT 10,
        activo                BIT           NOT NULL DEFAULT 1,
        -- Auditoría
        fecha_creacion        DATETIME2     NOT NULL DEFAULT GETDATE(),
        fecha_actualizacion   DATETIME2     NULL,
        usuario_creacion      VARCHAR(50)   NULL,
        usuario_actualizacion VARCHAR(50)   NULL,

        CONSTRAINT PK_carreras          PRIMARY KEY (id_carrera),
        CONSTRAINT UQ_carrera_codigo    UNIQUE (codigo)
    );
    PRINT '>> Tabla carreras creada.';
END
GO

-- ------------------------------------------------------------
-- 2.3 PROFESORES
-- Un profesor puede dictar uno o muchos cursos
-- ------------------------------------------------------------
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name = 'profesores' AND xtype = 'U')
BEGIN
    CREATE TABLE profesores (
        id_profesor           INT           IDENTITY(1,1) NOT NULL,
        dni                   VARCHAR(15)   NOT NULL,
        nombres               VARCHAR(100)  NOT NULL,
        apellidos             VARCHAR(100)  NOT NULL,
        email                 VARCHAR(100)  NULL,
        telefono              VARCHAR(20)   NULL,
        especialidad          VARCHAR(150)  NULL,
        activo                BIT           NOT NULL DEFAULT 1,
        -- Auditoría
        fecha_creacion        DATETIME2     NOT NULL DEFAULT GETDATE(),
        fecha_actualizacion   DATETIME2     NULL,
        usuario_creacion      VARCHAR(50)   NULL,
        usuario_actualizacion VARCHAR(50)   NULL,

        CONSTRAINT PK_profesores        PRIMARY KEY (id_profesor),
        CONSTRAINT UQ_profesor_dni      UNIQUE (dni)
    );
    PRINT '>> Tabla profesores creada.';
END
GO

-- ------------------------------------------------------------
-- 2.4 CURSOS
-- Cada carrera tiene varios cursos; cada curso tiene un profesor
-- ------------------------------------------------------------
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name = 'cursos' AND xtype = 'U')
BEGIN
    CREATE TABLE cursos (
        id_curso              INT           IDENTITY(1,1) NOT NULL,
        codigo                VARCHAR(20)   NOT NULL,
        nombre                VARCHAR(150)  NOT NULL,
        creditos              INT           NOT NULL DEFAULT 3,
        ciclo                 INT           NOT NULL DEFAULT 1,
        id_carrera            INT           NOT NULL,
        id_profesor           INT           NOT NULL,
        activo                BIT           NOT NULL DEFAULT 1,
        -- Auditoría
        fecha_creacion        DATETIME2     NOT NULL DEFAULT GETDATE(),
        fecha_actualizacion   DATETIME2     NULL,
        usuario_creacion      VARCHAR(50)   NULL,
        usuario_actualizacion VARCHAR(50)   NULL,

        CONSTRAINT PK_cursos             PRIMARY KEY (id_curso),
        CONSTRAINT UQ_curso_codigo       UNIQUE (codigo),
        CONSTRAINT FK_curso_carrera      FOREIGN KEY (id_carrera)  REFERENCES carreras(id_carrera),
        CONSTRAINT FK_curso_profesor     FOREIGN KEY (id_profesor) REFERENCES profesores(id_profesor)
    );
    PRINT '>> Tabla cursos creada.';
END
GO

-- ------------------------------------------------------------
-- 2.5 ESTUDIANTES
-- Borrado lógico: deleted_at registra fecha/hora exacta
-- ------------------------------------------------------------
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name = 'estudiantes' AND xtype = 'U')
BEGIN
    CREATE TABLE estudiantes (
        id_estudiante         INT           IDENTITY(1,1) NOT NULL,
        dni                   VARCHAR(15)   NOT NULL,
        nombres               VARCHAR(100)  NOT NULL,
        apellidos             VARCHAR(100)  NOT NULL,
        correo                VARCHAR(100)  NOT NULL,
        telefono              VARCHAR(20)   NULL,
        activo                BIT           NOT NULL DEFAULT 1,
        -- Borrado lógico (si deleted_at tiene valor = eliminado)
        deleted_at            DATETIME2     NULL,
        -- Auditoría
        fecha_creacion        DATETIME2     NOT NULL DEFAULT GETDATE(),
        fecha_actualizacion   DATETIME2     NULL,
        usuario_creacion      VARCHAR(50)   NULL,
        usuario_actualizacion VARCHAR(50)   NULL,

        CONSTRAINT PK_estudiantes         PRIMARY KEY (id_estudiante),
        CONSTRAINT UQ_estudiante_dni      UNIQUE (dni),
        CONSTRAINT UQ_estudiante_correo   UNIQUE (correo)
    );
    PRINT '>> Tabla estudiantes creada.';
END
GO


-- ============================================================
-- 3. TABLAS TRANSACCIONALES
-- ============================================================

-- ------------------------------------------------------------
-- 3.1 MATRICULAS (cabecera)
-- Un estudiante NO puede matricularse dos veces en la misma
-- carrera en el mismo periodo (validado por UNIQUE constraint)
-- ------------------------------------------------------------
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name = 'matriculas' AND xtype = 'U')
BEGIN
    CREATE TABLE matriculas (
        id_matricula          INT           IDENTITY(1,1) NOT NULL,
        nro_matricula         VARCHAR(20)   NOT NULL,
        periodo               VARCHAR(20)   NOT NULL,  -- Ej: 2024-I, 2024-II
        id_estudiante         INT           NOT NULL,
        id_carrera            INT           NOT NULL,
        id_promotor           INT           NOT NULL,  -- Obligatorio
        fecha_matricula       DATETIME2     NOT NULL DEFAULT GETDATE(),
        estado                VARCHAR(20)   NOT NULL DEFAULT 'ACTIVA', -- ACTIVA, ANULADA
        observacion           VARCHAR(300)  NULL,
        -- Auditoría (4 campos fecha/hora)
        fecha_creacion        DATETIME2     NOT NULL DEFAULT GETDATE(),
        fecha_actualizacion   DATETIME2     NULL,
        usuario_creacion      VARCHAR(50)   NULL,
        usuario_actualizacion VARCHAR(50)   NULL,

        CONSTRAINT PK_matriculas              PRIMARY KEY (id_matricula),
        CONSTRAINT UQ_matricula_nro           UNIQUE (nro_matricula),
        -- REGLA: un estudiante no puede estar en la misma carrera + periodo dos veces
        CONSTRAINT UQ_matricula_estudiante_periodo
            UNIQUE (id_estudiante, id_carrera, periodo),
        CONSTRAINT FK_matricula_estudiante    FOREIGN KEY (id_estudiante) REFERENCES estudiantes(id_estudiante),
        CONSTRAINT FK_matricula_carrera       FOREIGN KEY (id_carrera)    REFERENCES carreras(id_carrera),
        CONSTRAINT FK_matricula_promotor      FOREIGN KEY (id_promotor)   REFERENCES promotores(id_promotor)
    );
    PRINT '>> Tabla matriculas creada.';
END
GO

-- ------------------------------------------------------------
-- 3.2 DETALLE_MATRICULAS (líneas: cursos por matrícula)
-- ------------------------------------------------------------
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name = 'detalle_matriculas' AND xtype = 'U')
BEGIN
    CREATE TABLE detalle_matriculas (
        id_detalle            INT           IDENTITY(1,1) NOT NULL,
        id_matricula          INT           NOT NULL,
        id_curso              INT           NOT NULL,
        nota_final            DECIMAL(4,2)  NULL,
        estado_curso          VARCHAR(20)   NOT NULL DEFAULT 'MATRICULADO', -- MATRICULADO, APROBADO, DESAPROBADO, RETIRADO
        -- Auditoría
        fecha_creacion        DATETIME2     NOT NULL DEFAULT GETDATE(),
        fecha_actualizacion   DATETIME2     NULL,
        usuario_creacion      VARCHAR(50)   NULL,
        usuario_actualizacion VARCHAR(50)   NULL,

        CONSTRAINT PK_detalle_matriculas     PRIMARY KEY (id_detalle),
        -- Un curso no puede repetirse en la misma matrícula
        CONSTRAINT UQ_detalle_matricula_curso UNIQUE (id_matricula, id_curso),
        CONSTRAINT FK_detalle_matricula      FOREIGN KEY (id_matricula) REFERENCES matriculas(id_matricula),
        CONSTRAINT FK_detalle_curso          FOREIGN KEY (id_curso)     REFERENCES cursos(id_curso)
    );
    PRINT '>> Tabla detalle_matriculas creada.';
END
GO


-- ============================================================
-- 4. DATOS DE PRUEBA - TABLAS MAESTRAS
-- ============================================================

-- Promotores
IF NOT EXISTS (SELECT 1 FROM promotores)
BEGIN
    INSERT INTO promotores (codigo, nombres, apellidos, sede, telefono, email, usuario_creacion, fecha_creacion)
    VALUES
        ('PROM-001', 'Carlos',  'Mendoza',  'Sede Lima Centro',   '987001001', 'c.mendoza@uni.edu',  'admin', GETDATE()),
        ('PROM-002', 'Lucía',   'Paredes',  'Sede Miraflores',    '987002002', 'l.paredes@uni.edu',  'admin', GETDATE()),
        ('PROM-003', 'Roberto', 'Castillo', 'Sede San Isidro',    '987003003', 'r.castillo@uni.edu', 'admin', GETDATE());
    PRINT '>> Promotores insertados.';
END
GO

-- Carreras
IF NOT EXISTS (SELECT 1 FROM carreras)
BEGIN
    INSERT INTO carreras (codigo, nombre, descripcion, duracion_ciclos, usuario_creacion, fecha_creacion)
    VALUES
        ('ING-SIS', 'Ingeniería de Sistemas',       'Sistemas e informática',              10, 'admin', GETDATE()),
        ('ING-IND', 'Ingeniería Industrial',        'Procesos industriales y gestión',     10, 'admin', GETDATE()),
        ('ADM-EMP', 'Administración de Empresas',   'Gestión empresarial y negocios',       8, 'admin', GETDATE()),
        ('DER-CIV', 'Derecho',                      'Derecho civil y empresarial',         10, 'admin', GETDATE());
    PRINT '>> Carreras insertadas.';
END
GO

-- Profesores
IF NOT EXISTS (SELECT 1 FROM profesores)
BEGIN
    INSERT INTO profesores (dni, nombres, apellidos, email, especialidad, usuario_creacion, fecha_creacion)
    VALUES
        ('10000001', 'Mario',   'Torres',   'm.torres@uni.edu',   'Programación y BD',       'admin', GETDATE()),
        ('10000002', 'Elena',   'Quispe',   'e.quispe@uni.edu',   'Matemáticas',             'admin', GETDATE()),
        ('10000003', 'Jorge',   'Vega',     'j.vega@uni.edu',     'Gestión de Proyectos',    'admin', GETDATE()),
        ('10000004', 'Sofía',   'Ramos',    's.ramos@uni.edu',    'Redes y Comunicaciones',  'admin', GETDATE()),
        ('10000005', 'Andrés',  'Flores',   'a.flores@uni.edu',   'Derecho Civil',           'admin', GETDATE());
    PRINT '>> Profesores insertados.';
END
GO

-- Cursos (carrera Ingeniería de Sistemas = id 1)
IF NOT EXISTS (SELECT 1 FROM cursos)
BEGIN
    INSERT INTO cursos (codigo, nombre, creditos, ciclo, id_carrera, id_profesor, usuario_creacion, fecha_creacion)
    VALUES
        -- Ingeniería de Sistemas
        ('SIS-101', 'Fundamentos de Programación',    4, 1, 1, 1, 'admin', GETDATE()),
        ('SIS-102', 'Cálculo I',                      4, 1, 1, 2, 'admin', GETDATE()),
        ('SIS-201', 'Base de Datos I',                4, 2, 1, 1, 'admin', GETDATE()),
        ('SIS-202', 'Redes de Computadoras',          3, 2, 1, 4, 'admin', GETDATE()),
        -- Administración
        ('ADM-101', 'Gestión Empresarial',            3, 1, 3, 3, 'admin', GETDATE()),
        ('ADM-102', 'Contabilidad Básica',            3, 1, 3, 3, 'admin', GETDATE()),
        -- Derecho
        ('DER-101', 'Introducción al Derecho',        3, 1, 4, 5, 'admin', GETDATE());
    PRINT '>> Cursos insertados.';
END
GO

-- Estudiantes
IF NOT EXISTS (SELECT 1 FROM estudiantes)
BEGIN
    INSERT INTO estudiantes (dni, nombres, apellidos, correo, telefono, usuario_creacion, fecha_creacion)
    VALUES
        ('75112233', 'Ana María',   'Pérez Gómez',   'ana.perez@gmail.com',      '987654321', 'admin', GETDATE()),
        ('48996655', 'Luis Felipe', 'Torres Rivas',  'luisf.torres@outlook.com', '912345678', 'admin', GETDATE()),
        ('70114477', 'Carmen',      'Rojas Silva',   'crojas_99@yahoo.com',      '945612378', 'admin', GETDATE()),
        ('61234567', 'Miguel',      'Soto Pardo',    'm.soto@gmail.com',         '976543210', 'admin', GETDATE()),
        ('52345678', 'Patricia',    'Lima Cruz',     'p.lima@hotmail.com',       '965432109', 'admin', GETDATE());
    PRINT '>> Estudiantes insertados.';
END
GO


-- ============================================================
-- 5. DATOS DE PRUEBA - TABLAS TRANSACCIONALES
-- ============================================================

-- Matrículas
IF NOT EXISTS (SELECT 1 FROM matriculas)
BEGIN
    INSERT INTO matriculas (nro_matricula, periodo, id_estudiante, id_carrera, id_promotor, estado, usuario_creacion, fecha_creacion)
    VALUES
        ('MAT-2024I-001', '2024-I', 1, 1, 1, 'ACTIVA',  'admin', GETDATE()),  -- Ana → Sistemas
        ('MAT-2024I-002', '2024-I', 2, 1, 1, 'ACTIVA',  'admin', GETDATE()),  -- Luis → Sistemas
        ('MAT-2024I-003', '2024-I', 3, 3, 2, 'ACTIVA',  'admin', GETDATE()),  -- Carmen → Adm
        ('MAT-2024I-004', '2024-I', 4, 4, 3, 'ACTIVA',  'admin', GETDATE()),  -- Miguel → Derecho
        ('MAT-2024I-005', '2024-I', 5, 3, 2, 'ANULADA', 'admin', GETDATE()); -- Patricia → Adm (anulada)
    PRINT '>> Matrículas insertadas.';
END
GO

-- Detalle de matrículas
IF NOT EXISTS (SELECT 1 FROM detalle_matriculas)
BEGIN
    INSERT INTO detalle_matriculas (id_matricula, id_curso, estado_curso, usuario_creacion, fecha_creacion)
    VALUES
        -- Ana: Sistemas ciclo 1
        (1, 1, 'MATRICULADO', 'admin', GETDATE()),
        (1, 2, 'MATRICULADO', 'admin', GETDATE()),
        -- Luis: Sistemas ciclo 1
        (2, 1, 'MATRICULADO', 'admin', GETDATE()),
        (2, 2, 'MATRICULADO', 'admin', GETDATE()),
        -- Carmen: Administración
        (3, 5, 'MATRICULADO', 'admin', GETDATE()),
        (3, 6, 'MATRICULADO', 'admin', GETDATE()),
        -- Miguel: Derecho
        (4, 7, 'MATRICULADO', 'admin', GETDATE());
    PRINT '>> Detalle de matrículas insertado.';
END
GO


-- ============================================================
-- 6. PROCEDIMIENTO ALMACENADO
-- Reporte de matrículas por periodo con promotor asignado
-- Uso: EXEC sp_ReporteMatriculas @periodo = '2024-I'
-- ============================================================
CREATE OR ALTER PROCEDURE sp_ReporteMatriculas
    @periodo     VARCHAR(20) = NULL,
    @id_carrera  INT         = NULL
AS
BEGIN
    SET NOCOUNT ON;

    IF @periodo IS NULL
        SET @periodo = '2024-I';

    SELECT
        m.nro_matricula,
        m.periodo,
        CONVERT(VARCHAR(10), m.fecha_matricula, 103)        AS fecha_matricula,
        e.dni,
        e.nombres + ' ' + e.apellidos                       AS estudiante,
        e.correo,
        c.nombre                                            AS carrera,
        p.nombres + ' ' + p.apellidos                       AS promotor,
        p.sede,
        COUNT(dm.id_detalle)                                AS cursos_matriculados,
        m.estado
    FROM matriculas m
    INNER JOIN estudiantes e         ON m.id_estudiante = e.id_estudiante
    INNER JOIN carreras c            ON m.id_carrera    = c.id_carrera
    INNER JOIN promotores p          ON m.id_promotor   = p.id_promotor
    LEFT  JOIN detalle_matriculas dm ON m.id_matricula  = dm.id_matricula
    WHERE m.periodo = @periodo
      AND (e.deleted_at IS NULL)             -- excluir estudiantes eliminados lógicamente
      AND (@id_carrera IS NULL OR m.id_carrera = @id_carrera)
    GROUP BY
        m.nro_matricula, m.periodo, m.fecha_matricula,
        e.dni, e.nombres, e.apellidos, e.correo,
        c.nombre, p.nombres, p.apellidos, p.sede, m.estado
    ORDER BY m.fecha_matricula DESC;
END
GO

PRINT '>> Script matriculas_db.sql ejecutado correctamente.';
GO
