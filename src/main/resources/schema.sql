CREATE TABLE IF NOT EXISTS empleados (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre      VARCHAR(100) NOT NULL,
    apellido    VARCHAR(100) NOT NULL,
    rut         VARCHAR(12)  NOT NULL UNIQUE,
    cargo       VARCHAR(100) NOT NULL,
    salario_base DECIMAL(12,2) NOT NULL,
    bono        DECIMAL(12,2) DEFAULT 0,
    descuentos  DECIMAL(12,2) DEFAULT 0
);
