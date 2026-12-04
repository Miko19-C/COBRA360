ALTER TABLE promesa_pago ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
CREATE TABLE cambio_promesa (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    id_promesa BIGINT NOT NULL,
    monto_anterior DECIMAL(12,2) NOT NULL,
    fecha_anterior DATE NOT NULL,
    version_esperada BIGINT NOT NULL,
    usuario VARCHAR(100) NOT NULL,
    motivo VARCHAR(300) NOT NULL,
    creado DATETIME(6) NOT NULL,
    deshecho BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_cambio_promesa FOREIGN KEY (id_promesa) REFERENCES promesa_pago(id_promesa),
    INDEX ix_cambio_ultimo (id_promesa, deshecho, id)
);
CREATE TABLE notificacion_evento (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    usuario VARCHAR(100) NOT NULL,
    tipo VARCHAR(50) NOT NULL,
    mensaje VARCHAR(1000) NOT NULL,
    creado DATETIME(6) NOT NULL
);
