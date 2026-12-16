-- VITALE CENTRO DE ENTRENAMIENTO

DROP
DATABASE IF EXISTS vitale_db;
CREATE
DATABASE vitale_db;
USE
vitale_db;

-- 1. Tabla SOCIO
CREATE TABLE socio
(
    rut             VARCHAR(12)  NOT NULL,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono        VARCHAR(9)   NOT NULL,
    CONSTRAINT pk_socio PRIMARY KEY (rut)
);

-- 2. Tabla Superclase: PLAN_ENTRENAMIENTO
CREATE TABLE plan_entrenamiento
(
    codigo_plan    VARCHAR(8)  NOT NULL,
    tipo_plan      VARCHAR(10) NOT NULL,
    duracion_meses INT         NOT NULL,
    estado         VARCHAR(20) NOT NULL DEFAULT 'Pendiente pago',
    rut_socio      VARCHAR(12) NOT NULL,
    CONSTRAINT pk_plan PRIMARY KEY (codigo_plan),
    CONSTRAINT fk_plan_socio FOREIGN KEY (rut_socio) REFERENCES socio (rut)
);

-- 3. Tabla Subclase: PLAN_SALA 
CREATE TABLE plan_sala
(
    codigo_plan            VARCHAR(8)  NOT NULL,
    turno_acceso           VARCHAR(10) NOT NULL,
    incluye_zona_funcional BOOLEAN     NOT NULL,
    CONSTRAINT pk_plan_sala PRIMARY KEY (codigo_plan),
    CONSTRAINT fk_sala_plan FOREIGN KEY (codigo_plan) REFERENCES plan_entrenamiento (codigo_plan)
);

-- 4. Tabla Subclase: PLAN_CLASES
CREATE TABLE plan_clases
(
    codigo_plan           VARCHAR(8)  NOT NULL,
    disciplina            VARCHAR(15) NOT NULL,
    pase_libre_multiclase BOOLEAN     NOT NULL,
    CONSTRAINT pk_plan_clases PRIMARY KEY (codigo_plan),
    CONSTRAINT fk_clases_plan FOREIGN KEY (codigo_plan) REFERENCES plan_entrenamiento (codigo_plan)
);

-- DATOS DE PRUEBA INICIALES (Ficticios)
INSERT INTO socio (rut, nombre_completo, telefono)
VALUES ('18456789-3', 'Camila Andrea Soto Pérez', '987654321'),
       ('19234567-8', 'Matías Ignacio Rojas Silva', '976543210'),
       ('17890123-K', 'Valentina Paz Muñoz Castro', '965432109');

INSERT INTO plan_entrenamiento (codigo_plan, tipo_plan, duracion_meses, estado, rut_socio)
VALUES ('PLN-0001', 'SALA', 3, 'Activo', '18456789-3'),
       ('PLN-0002', 'CLASES', 6, 'Pendiente pago', '19234567-8'),
       ('PLN-0003', 'SALA', 1, 'Finalizado', '17890123-K');

INSERT INTO plan_sala (codigo_plan, turno_acceso, incluye_zona_funcional)
VALUES ('PLN-0001', 'Full', TRUE),
       ('PLN-0003', 'Mañana', FALSE);

INSERT INTO plan_clases (codigo_plan, disciplina, pase_libre_multiclase)
VALUES ('PLN-0002', 'Crossfit', TRUE);