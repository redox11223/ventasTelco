-- Usuarios seed. Los hashes BCrypt corresponden a las credenciales del enunciado.
INSERT INTO usuarios (username, password_hash, rol, supervisor_id, activo)
VALUES
    ('admin', '$2a$10$czmBKJa7YDKYO15/RvD.K.mBQ/TxzsRK47XQA5NsVem0K6Bqn7prm', 'ADMIN', NULL, TRUE),
    ('back1', '$2a$10$dLI6PBrtbRgr10UMl5kME.Z.e2Rp0LmnWKRfCup0/GA7O2lEbxgBS', 'BACKOFFICE', NULL, TRUE),
    ('supervisor1', '$2a$10$JdKIlnlNz.Exs6o7VOIsl.O8NVzjnw9/IMlsIV6XuROtw6/jXG73S', 'SUPERVISOR', NULL, TRUE)
ON CONFLICT (username) DO NOTHING;

INSERT INTO usuarios (username, password_hash, rol, supervisor_id, activo)
SELECT
    'agente1',
    '$2a$10$Z4zb6yXTrOd8I1bDssJYj.Wot3ad8OSnfj7HpMbon1yJZM8FjNNdK',
    'AGENTE',
    supervisor.id,
    TRUE
FROM usuarios supervisor
WHERE supervisor.username = 'supervisor1'
ON CONFLICT (username) DO NOTHING;

-- Normaliza instalaciones creadas con la convención anterior de códigos seed.
UPDATE ventas
SET codigo_llamada = CASE codigo_llamada
    WHEN 'CALL-SEED-001' THEN 'CALL-A1B2C3D4E501'
    WHEN 'CALL-SEED-002' THEN 'CALL-A1B2C3D4E502'
    WHEN 'CALL-SEED-003' THEN 'CALL-A1B2C3D4E503'
    WHEN 'CALL-SEED-004' THEN 'CALL-A1B2C3D4E504'
    WHEN 'CALL-SEED-005' THEN 'CALL-A1B2C3D4E505'
    WHEN 'CALL-SEED-006' THEN 'CALL-A1B2C3D4E506'
    WHEN 'CALL-SEED-007' THEN 'CALL-A1B2C3D4E507'
END
WHERE codigo_llamada IN (
    'CALL-SEED-001',
    'CALL-SEED-002',
    'CALL-SEED-003',
    'CALL-SEED-004',
    'CALL-SEED-005',
    'CALL-SEED-006',
    'CALL-SEED-007'
);

-- Ventas variadas para listados, validación de backoffice y reportes del supervisor.
INSERT INTO ventas (
    agente_id,
    dni_cliente,
    nombre_cliente,
    telefono_cliente,
    direccion_cliente,
    plan_actual,
    plan_nuevo,
    codigo_llamada,
    producto,
    monto,
    estado,
    motivo_rechazo,
    fecha_registro,
    fecha_validacion
)
SELECT
    agente.id,
    seed.dni_cliente,
    seed.nombre_cliente,
    seed.telefono_cliente,
    seed.direccion_cliente,
    seed.plan_actual,
    seed.plan_nuevo,
    seed.codigo_llamada,
    'FIJA_HOGAR',
    seed.monto,
    seed.estado,
    seed.motivo_rechazo,
    seed.fecha_registro,
    seed.fecha_validacion
FROM usuarios agente
CROSS JOIN (
    VALUES
        ('72845136', 'Ana Torres', '987654321', 'Av. Arequipa 123, Lima', 'Internet 100 Mbps', 'Internet 300 Mbps', 'CALL-A1B2C3D4E501', 89.90, 'PENDIENTE', NULL, CURRENT_TIMESTAMP - INTERVAL '1 day', NULL),
        ('45128763', 'Luis Mendoza', '912345678', 'Jr. Junín 450, Lima', 'Internet 200 Mbps', 'Internet 500 Mbps', 'CALL-A1B2C3D4E502', 129.90, 'PENDIENTE', NULL, CURRENT_TIMESTAMP - INTERVAL '2 days', NULL),
        ('20123456789', 'Comercial Sol SAC', '923456789', 'Av. Canadá 890, Lima', 'Internet 100 Mbps', 'Internet 400 Mbps', 'CALL-A1B2C3D4E503', 109.90, 'APROBADA', NULL, CURRENT_TIMESTAMP - INTERVAL '3 days', CURRENT_TIMESTAMP - INTERVAL '2 days'),
        ('60451278', 'María Quispe', '934567891', 'Calle Las Flores 87, Callao', 'Internet 50 Mbps', 'Internet 200 Mbps', 'CALL-A1B2C3D4E504', 79.90, 'RECHAZADA', 'La dirección no cuenta con cobertura', CURRENT_TIMESTAMP - INTERVAL '5 days', CURRENT_TIMESTAMP - INTERVAL '4 days'),
        ('85632147', 'Carlos Rojas', '945678912', 'Av. La Marina 640, Lima', 'Internet 150 Mbps', 'Internet 500 Mbps', 'CALL-A1B2C3D4E505', 139.90, 'APROBADA', NULL, CURRENT_TIMESTAMP - INTERVAL '8 days', CURRENT_TIMESTAMP - INTERVAL '7 days'),
        ('10293847', 'Rosa Vargas', '956789123', 'Jr. Puno 210, Lima', 'Internet 100 Mbps', 'Internet 300 Mbps', 'CALL-A1B2C3D4E506', 94.90, 'RECHAZADA', 'Datos del titular no coinciden', CURRENT_TIMESTAMP - INTERVAL '12 days', CURRENT_TIMESTAMP - INTERVAL '11 days'),
        ('20987654321', 'Servicios Norte EIRL', '967891234', 'Av. Túpac Amaru 1500, Lima', 'Internet 200 Mbps', 'Internet 600 Mbps', 'CALL-A1B2C3D4E507', 159.90, 'APROBADA', NULL, CURRENT_TIMESTAMP - INTERVAL '18 days', CURRENT_TIMESTAMP - INTERVAL '17 days')
) AS seed(
    dni_cliente,
    nombre_cliente,
    telefono_cliente,
    direccion_cliente,
    plan_actual,
    plan_nuevo,
    codigo_llamada,
    monto,
    estado,
    motivo_rechazo,
    fecha_registro,
    fecha_validacion
)
WHERE agente.username = 'agente1'
ON CONFLICT (codigo_llamada) DO NOTHING;

-- Decisiones de backoffice correspondientes a las ventas seed ya procesadas.
INSERT INTO venta_auditoria (
    venta_id,
    estado_anterior,
    estado_nuevo,
    usuario_id,
    motivo,
    fecha
)
SELECT
    venta.id,
    'PENDIENTE',
    venta.estado,
    operador.id,
    venta.motivo_rechazo,
    venta.fecha_validacion
FROM ventas venta
CROSS JOIN usuarios operador
WHERE operador.username = 'back1'
  AND venta.codigo_llamada IN (
      'CALL-A1B2C3D4E501',
      'CALL-A1B2C3D4E502',
      'CALL-A1B2C3D4E503',
      'CALL-A1B2C3D4E504',
      'CALL-A1B2C3D4E505',
      'CALL-A1B2C3D4E506',
      'CALL-A1B2C3D4E507'
  )
  AND venta.estado IN ('APROBADA', 'RECHAZADA')
  AND venta.fecha_validacion IS NOT NULL
  AND NOT EXISTS (
      SELECT 1
      FROM venta_auditoria auditoria
      WHERE auditoria.venta_id = venta.id
        AND auditoria.estado_nuevo = venta.estado
  );
