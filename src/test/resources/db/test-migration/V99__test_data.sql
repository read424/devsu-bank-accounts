-- Test seed data: cliente requerido por los escenarios Karate / integración
INSERT INTO clientes_mirror (id, cliente_id, nombre, estado)
VALUES (9001, 'CLI001', 'Cliente Test Karate', true)
ON CONFLICT DO NOTHING;
