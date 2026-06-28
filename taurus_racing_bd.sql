CREATE DATABASE IF NOT EXISTS taurus_racing;
USE taurus_racing;

CREATE TABLE IF NOT EXISTS componentes (
componente_id INT NOT NULL AUTO_INCREMENT,
nombre VARCHAR(100) NOT NULL,
tipo VARCHAR(100) NOT NULL,
km_acumulado DECIMAL(10,2) NOT NULL DEFAULT 0.00,
km_limite DECIMAL(10,2) NOT NULL,
estado VARCHAR(20) NOT NULL DEFAULT 'Nuevo',
temporada INT NOT NULL,
PRIMARY KEY (componente_id)
);

CREATE TABLE IF NOT EXISTS circuitos (
circuito_id INT NOT NULL AUTO_INCREMENT,
nombre VARCHAR(100) NOT NULL,
pais VARCHAR(80)  NOT NULL,
long_vuelta  DECIMAL(8,3) NOT NULL,
PRIMARY KEY (circuito_id)
);

CREATE TABLE IF NOT EXISTS sesiones (
sesion_id INT NOT NULL AUTO_INCREMENT,
tipo VARCHAR(30) NOT NULL,
fecha DATE NOT NULL,
km_recorridos DECIMAL(10,2) NOT NULL,
circuito_id INT NOT NULL,
PRIMARY KEY (sesion_id),
FOREIGN KEY (circuito_id) REFERENCES circuitos(circuito_id)
);

CREATE TABLE IF NOT EXISTS monoplaza (
monoplaza_id INT NOT NULL AUTO_INCREMENT,
piloto VARCHAR(100) NOT NULL,
chasis VARCHAR(50) NOT NULL,
temporada INT NOT NULL,
PRIMARY KEY (monoplaza_id)
);

CREATE TABLE IF NOT EXISTS monoplaza_componentes (
id INT NOT NULL AUTO_INCREMENT,
monoplaza_id INT NOT NULL,
componente_id INT NOT NULL,
fecha_instalacion DATE NOT NULL,
activo TINYINT NOT NULL DEFAULT 1,
PRIMARY KEY (id),
FOREIGN KEY (monoplaza_id)  REFERENCES monoplaza(monoplaza_id),
FOREIGN KEY (componente_id) REFERENCES componentes(componente_id)
);

CREATE TABLE IF NOT EXISTS alertas (
alerta_id INT NOT NULL AUTO_INCREMENT,
tipo VARCHAR(50) NOT NULL,
fecha DATE NOT NULL,
descripcion VARCHAR(255) NOT NULL,
componente_id INT NOT NULL,
PRIMARY KEY (alerta_id),
FOREIGN KEY (componente_id) REFERENCES componentes(componente_id)
);

-- A. Carga de Circuitos (Longitudes reales en kilómetros) [cite: 1320-1321]
INSERT INTO circuitos (nombre, pais, long_vuelta) VALUES
('Circuito de Spa-Francorchamps', 'Bélgica', 7.004),
('Circuito de Monza', 'Italia', 5.793),
('Circuito de Silverstone', 'Reino Unido', 5.891);

-- B. Carga de Monoplazas y Pilotos
INSERT INTO monoplaza (piloto, chasis, temporada) VALUES
('Charles Leclerc', 'SF-26', 2026),
('Lewis Hamilton', 'SF-26B', 2026);

-- C. Carga de Componentes Críticos (Motores y Transmisión)
-- Incluye la columna 'temporada' tal como la definiste en tu tabla
INSERT INTO componentes (nombre, tipo, km_acumulado, km_limite, estado, temporada) VALUES
('Motor de Combustión Interna ICE-01', 'ICE', 0.00, 4000.00, 'Nuevo', 2026),
('Turbocharger TC-01', 'TC', 0.00, 4000.00, 'Nuevo', 2026),
('Caja de Cambios Principal CX-01', 'CajaCambios', 1200.00, 3500.00, 'Nuevo', 2026),
('MGU-K Unidad Cinética', 'MGU-K', 3400.00, 4000.00, 'Nuevo', 2026);

-- D. Historial de Asignación (Tabla Intermedia)
-- Vincula los componentes al auto de Leclerc (monoplaza_id = 1)
INSERT INTO monoplaza_componentes (monoplaza_id, componente_id, fecha_instalacion, activo) VALUES
(1, 1, '2026-03-01', 1),
(1, 2, '2026-03-01', 1),
(1, 3, '2026-03-01', 1),
(1, 4, '2026-04-15', 1);

-- E. Carga de Sesiones de Pista
-- Registra un Gran Premio en Spa (circuito_id = 1)
INSERT INTO sesiones (tipo, fecha, km_recorridos, circuito_id) VALUES
('Gran Premio', '2026-05-10', 308.17, 1);

-- F. Registro de Alertas Preventivas de Fatiga (Componente 4 con 3400 km)
INSERT INTO alertas (tipo, fecha, descripcion, componente_id) VALUES
('Mantenimiento Preventivo', '2026-05-12', 'Componente MGU-K ha superado el 80% de su vida útil operativa.', 4);

SELECT 
m.piloto AS 'Piloto',
m.chasis AS 'Monoplaza Chasis',
c.nombre AS 'Componente',
c.tipo AS 'Categoría',
c.km_acumulado AS 'Kilometraje Actual',
c.km_limite AS 'Límite Técnico',
c.estado AS 'Estado Componente'
FROM monoplaza_componentes mc
JOIN monoplaza m ON mc.monoplaza_id = m.monoplaza_id
JOIN componentes c ON mc.componente_id = c.componente_id
WHERE mc.activo = 1;

SELECT 
a.fecha AS 'Fecha Alerta',
a.tipo AS 'Prioridad',
c.nombre AS 'Pieza Afectada',
a.descripcion AS 'Detalle de Alerta'
FROM alertas a
JOIN componentes c ON a.componente_id = c.componente_id
ORDER BY a.fecha DESC;

DELETE FROM alertas;
DELETE FROM monoplaza_componentes;
DELETE FROM sesiones;
DELETE FROM componentes;
DELETE FROM monoplaza;
DELETE FROM circuitos;
