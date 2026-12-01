-- =====================================================================
--  Datos de prueba (opcional)
--  Usuario: faparrac@gmail.com / EpsTest1234*
--  30 solicitudes (POS y NO POS) con fechas repartidas en los últimos
--  días, para revisar la paginación, la búsqueda y el ordenamiento.
--  Docker lo ejecuta después de eps_db.sql al crear el volumen.
-- =====================================================================
SET NAMES utf8mb4;
USE eps_db;

-- Contraseña EpsTest1234* (hash BCrypt)
INSERT IGNORE INTO usuarios (nombre, email, password, fecha_creacion) VALUES
('FELIPE CORTES', 'faparrac@gmail.com',
 '$2a$10$Xe5tonZo.59gjmbSw0tDNOYA2U4.pjjQkNmCIqiDpc3ioCVC6zyDq', NOW(6) - INTERVAL 31 DAY);

SET @usuario_id = (SELECT id FROM usuarios WHERE email = 'faparrac@gmail.com');

INSERT INTO solicitudes (usuario_id, medicamento_id, numero_orden, direccion, telefono, correo, fecha_creacion)
WITH RECURSIVE n AS (SELECT 1 AS i UNION ALL SELECT i + 1 FROM n WHERE i < 30)
SELECT @usuario_id,
       m.id,
       IF(m.tipo = 'NO_POS', CONCAT('ORD-2026-', LPAD(n.i, 4, '0')), NULL),
       IF(m.tipo = 'NO_POS', CONCAT('Calle ', 10 + n.i, ' # ', n.i, '-', 20 + n.i, ', Bogotá'), NULL),
       IF(m.tipo = 'NO_POS', CONCAT('300', LPAD(1000000 + n.i * 37, 7, '0')), NULL),
       IF(m.tipo = 'NO_POS', 'faparrac@gmail.com', NULL),
       NOW(6) - INTERVAL (31 - n.i) DAY - INTERVAL (n.i * 47) MINUTE
FROM n
JOIN medicamentos m
  ON m.codigo = ELT(((n.i - 1) % 13) + 1,
       'MED-001', 'MED-101', 'MED-002', 'MED-003', 'MED-102', 'MED-004', 'MED-005',
       'MED-103', 'MED-006', 'MED-007', 'MED-104', 'MED-008', 'MED-105')
WHERE @usuario_id IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM solicitudes WHERE usuario_id = @usuario_id);
