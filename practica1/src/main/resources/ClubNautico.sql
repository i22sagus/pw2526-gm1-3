-- =========================================================
-- SCRIPT SQL - Modelo de Club Náutico
-- =========================================================

-- =========================================================
-- 1. Tabla INSCRIPCION
-- =========================================================
CREATE TABLE INSCRIPCION (
    inscripcion_id INT PRIMARY KEY,
    tipo VARCHAR(20) CHECK (tipo IN ('individual', 'familiar')),
    cuota DECIMAL(10,2),
    fecha_creacion DATE
);

-- =========================================================
-- 2. Tabla PATRON
-- =========================================================
-- Agregado campo tipo para distinguir entre patrones socio y empleado
CREATE TABLE PATRON (
    dni_patron VARCHAR(15) PRIMARY KEY,
    nombre VARCHAR(50),
    apellidos VARCHAR(50),
    fecha_nacimiento DATE,
    fecha_titulo DATE,
    tipo VARCHAR(20) CHECK (tipo IN ('socio', 'empleado'))
);

-- =========================================================
-- 3. Tabla EMBARCACION
-- =========================================================
CREATE TABLE EMBARCACION (
    matricula VARCHAR(20) PRIMARY KEY,
    tipo VARCHAR(30),
    nombre VARCHAR(50) UNIQUE,
    plazas INT,
    eslora DECIMAL(6,2),
    manga DECIMAL(6,2),
    calado DECIMAL(6,2),
    patron_id VARCHAR(15),
    FOREIGN KEY (patron_id) REFERENCES PATRON(dni_patron)
);

-- =========================================================
-- 4. Tabla SOCIO
-- =========================================================
CREATE TABLE SOCIO (
    dni VARCHAR(15) PRIMARY KEY,
    nombre VARCHAR(50),
    apellidos VARCHAR(50),
    fecha_nacimiento DATE,
    direccion VARCHAR(100),
    fecha_alta DATE,
    titulo_patron BOOLEAN,    -- ¿Patrón náutico?
    es_titular BOOLEAN,       -- ¿Titular de inscripción?
    inscripcion_id INT,
    FOREIGN KEY (inscripcion_id) REFERENCES INSCRIPCION(inscripcion_id)
);

-- =========================================================
-- 5. Tabla ALQUILER
-- =========================================================
CREATE TABLE ALQUILER (
    alquiler_id INT PRIMARY KEY,
    inscripcion_id INT,
    matricula VARCHAR(20),
    fecha_inicio DATE,
    fecha_fin DATE,
    plazas INT,
    precio_total DECIMAL(10,2),
    FOREIGN KEY (inscripcion_id) REFERENCES INSCRIPCION(inscripcion_id),
    FOREIGN KEY (matricula) REFERENCES EMBARCACION(matricula)
);

-- =========================================================
-- 6. Tabla RESERVA
-- =========================================================
CREATE TABLE RESERVA (
    reserva_id INT PRIMARY KEY,
    dni VARCHAR(15),
    matricula VARCHAR(20),
    fecha DATE,
    plazas INT,
    proposito VARCHAR(100),
    precio DECIMAL(10,2),
    FOREIGN KEY (dni) REFERENCES SOCIO(dni),
    FOREIGN KEY (matricula) REFERENCES EMBARCACION(matricula)
);

-- =========================================================
-- 7. Tabla VIAJAN (relación N:M entre SOCIO y ALQUILER)
-- =========================================================
CREATE TABLE VIAJAN (
    dni VARCHAR(15),
    alquiler_id INT,
    PRIMARY KEY (dni, alquiler_id),
    FOREIGN KEY (dni) REFERENCES SOCIO(dni),
    FOREIGN KEY (alquiler_id) REFERENCES ALQUILER(alquiler_id)
);
