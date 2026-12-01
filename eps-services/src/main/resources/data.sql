-- Datos de ejemplo para H2 (solo desarrollo local; en MySQL los carga database/eps_db.sql)
INSERT INTO medicamentos (codigo, nombre, presentacion, tipo) VALUES
('MED-001', 'Acetaminofén 500 mg', 'Tableta - caja x 20', 'POS'),
('MED-002', 'Ibuprofeno 400 mg', 'Tableta - caja x 30', 'POS'),
('MED-003', 'Amoxicilina 500 mg', 'Cápsula - caja x 21', 'POS'),
('MED-004', 'Losartán 50 mg', 'Tableta - caja x 30', 'POS'),
('MED-005', 'Metformina 850 mg', 'Tableta - caja x 30', 'POS'),
('MED-006', 'Omeprazol 20 mg', 'Cápsula - caja x 30', 'POS'),
('MED-007', 'Salbutamol 100 mcg', 'Inhalador x 200 dosis', 'POS'),
('MED-008', 'Loratadina 10 mg', 'Tableta - caja x 10', 'POS'),
('MED-101', 'Adalimumab 40 mg', 'Jeringa prellenada x 2', 'NO_POS'),
('MED-102', 'Rivaroxabán 20 mg', 'Tableta - caja x 28', 'NO_POS'),
('MED-103', 'Sitagliptina 100 mg', 'Tableta - caja x 28', 'NO_POS'),
('MED-104', 'Insulina glargina 100 UI/ml', 'Lapicero prellenado x 3 ml', 'NO_POS'),
('MED-105', 'Esomeprazol 40 mg', 'Tableta - caja x 14', 'NO_POS');
