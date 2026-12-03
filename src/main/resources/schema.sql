-- DDL: modelo normalizado (3FN)
CREATE TABLE IF NOT EXISTS estados (
    id_estado   SMALLINT     PRIMARY KEY,
    nombre      VARCHAR(40)  NOT NULL UNIQUE,
    descripcion VARCHAR(150) NOT NULL
);

CREATE TABLE IF NOT EXISTS tipo_prestamo (
    id_tipo_prestamo      BIGSERIAL     PRIMARY KEY,
    nombre                VARCHAR(60)   NOT NULL UNIQUE,
    monto_minimo          NUMERIC(15,2) NOT NULL CHECK (monto_minimo >= 0),
    monto_maximo          NUMERIC(15,2) NOT NULL,
    tasa_interes          NUMERIC(6,3)  NOT NULL CHECK (tasa_interes >= 0),
    validacion_automatica BOOLEAN       NOT NULL DEFAULT FALSE,
    CHECK (monto_maximo >= monto_minimo)
);

CREATE TABLE IF NOT EXISTS solicitud (
    id_solicitud        BIGSERIAL     PRIMARY KEY,
    monto               NUMERIC(15,2) NOT NULL CHECK (monto > 0),
    plazo               INTEGER       NOT NULL CHECK (plazo > 0),
    email               VARCHAR(120)  NOT NULL,
    documento_identidad VARCHAR(20)   NOT NULL,
    id_estado           SMALLINT      NOT NULL REFERENCES estados (id_estado),
    id_tipo_prestamo    BIGINT        NOT NULL REFERENCES tipo_prestamo (id_tipo_prestamo),
    fecha_creacion      TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_solicitud_estado ON solicitud (id_estado);
CREATE INDEX IF NOT EXISTS idx_solicitud_email ON solicitud (email);

-- DML: datos maestros
INSERT INTO estados (id_estado, nombre, descripcion) VALUES
    (1, 'PENDIENTE_REVISION', 'Pendiente de revision'),
    (2, 'RECHAZADA',          'Rechazada'),
    (3, 'REVISION_MANUAL',    'Revision manual'),
    (4, 'APROBADA',           'Aprobada')
ON CONFLICT (id_estado) DO NOTHING;

-- tasa_interes = tasa MENSUAL en porcentaje (1.5 = 1.5% mes vencido).
-- En una BD nueva quedan con id 1..4 en este orden.
INSERT INTO tipo_prestamo (nombre, monto_minimo, monto_maximo, tasa_interes, validacion_automatica) VALUES
    ('LIBRE_INVERSION', 1000000,  50000000,  1.80, TRUE),
    ('VEHICULO',        10000000, 150000000, 1.20, FALSE),
    ('VIVIENDA',        30000000, 500000000, 0.95, FALSE),
    ('EDUCACION',       500000,   30000000,  1.10, TRUE)
ON CONFLICT (nombre) DO NOTHING;
