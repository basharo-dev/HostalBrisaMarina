DROP DATABASE IF EXISTS hostal_brisa_marina;
CREATE DATABASE hostal_brisa_marina CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE hostal_brisa_marina;

-- Tabla maestra: Huésped titular (C4)
CREATE TABLE huespedes (
                           documento_identidad VARCHAR(20) PRIMARY KEY,
                           nombre_completo VARCHAR(100) NOT NULL,
                           correo VARCHAR(100) NOT NULL
);


CREATE TABLE reservas (
                          codigo VARCHAR(9) PRIMARY KEY,
                          documento_huesped VARCHAR(20) NOT NULL,
                          tipo_habitacion ENUM('Individual', 'Doble', 'Suite') NOT NULL,
                          fecha_ingreso DATE NOT NULL,
                          noches INT NOT NULL CHECK (noches BETWEEN 1 AND 30),
                          cantidad_huespedes INT NOT NULL CHECK (cantidad_huespedes BETWEEN 1 AND 4),
                          estado ENUM('Confirmada', 'Check-in', 'Check-out', 'Facturada') NOT NULL DEFAULT 'Confirmada',

                          tipo_cama VARCHAR(20) NULL,
                          escritorio BOOLEAN NULL,

                          configuracion_camas VARCHAR(25) NULL,
                          vista VARCHAR(15) NULL,

                          jacuzzi BOOLEAN NULL,
                          desayuno_habitacion BOOLEAN NULL,
                          CONSTRAINT fk_reserva_huesped FOREIGN KEY (documento_huesped)
                              REFERENCES huespedes(documento_identidad)
                              ON UPDATE CASCADE
                              ON DELETE RESTRICT
);

INSERT INTO huespedes (documento_identidad, nombre_completo, correo) VALUES
     ('18.456.789-2', 'Camila Valdes', 'camila.valdes@ejemplo.cl'),
     ('15.987.321-K', 'Rodrigo Mendoza', 'rmendoza@ejemplo.cl'),
     ('P9048271', 'Elena Rostova', 'elena.rostova@ejemplo.com');

INSERT INTO reservas (
    codigo, documento_huesped, tipo_habitacion, fecha_ingreso, noches, cantidad_huespedes, estado,
    tipo_cama, escritorio, configuracion_camas, vista, jacuzzi, desayuno_habitacion
) VALUES
      ('RSV000101', '18.456.789-2', 'Individual', '2026-12-15', 3, 1, 'Confirmada', '1,5 plazas', TRUE, NULL, NULL, NULL, NULL),
      ('RSV000102', '18.456.789-2', 'Doble', '2026-12-20', 4, 2, 'Check-in', NULL, NULL, 'Matrimonial', 'Mar', NULL, NULL),
      ('RSV000103', '18.456.789-2', 'Suite', '2027-01-05', 2, 2, 'Confirmada', NULL, NULL, NULL, NULL, TRUE, TRUE),
      ('RSV000104', '15.987.321-K', 'Doble', '2026-12-18', 5, 2, 'Check-out', NULL, NULL, 'Dos individuales', 'Jardín', NULL, NULL),
      ('RSV000105', 'P9048271', 'Suite', '2026-12-22', 3, 3, 'Facturada', NULL, NULL, NULL, NULL, FALSE, TRUE);