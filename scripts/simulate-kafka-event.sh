#!/usr/bin/env bash
# ============================================================
# simulate-kafka-event.sh
# Publica un CustomerCreatedEvent en el topic customer-events
# usando el cliente Kafka del propio proyecto (via mvn exec:java)
# y verifica que el registro haya llegado a clientes_mirror.
#
# Uso:
#   ./scripts/simulate-kafka-event.sh [clienteId] [nombre] [id]
#
# Ejemplos:
#   ./scripts/simulate-kafka-event.sh
#   ./scripts/simulate-kafka-event.sh CLI-001 "Juan Perez" 100
# ============================================================

BOOTSTRAP=${KAFKA_BOOTSTRAP:-"localhost:9092"}
CLIENTE_ID=${1:-"CLI-$(date +%s)"}
NOMBRE=${2:-"Cliente Prueba"}
ID=${3:-"999"}

DB_HOST=${DB_HOST:-"localhost"}
DB_PORT=${DB_PORT:-"5432"}
DB_NAME=${DB_NAME:-"bank_accounts"}
DB_USER=${DB_USER:-"postgres"}
DB_PASS=${DB_PASS:-"12345"}

PROJECT_DIR="$(cd "$(dirname "$0")/.." && pwd)"

echo "========================================"
echo " Simulador de evento Kafka"
echo " Bootstrap : $BOOTSTRAP"
echo " clienteId : $CLIENTE_ID"
echo " nombre    : $NOMBRE"
echo "========================================"

# Publicar el evento usando KafkaEventSimulator via Maven
cd "$PROJECT_DIR" && mvn -q exec:java \
  -Dexec.mainClass="com.devsu.bank_accounts.tools.KafkaEventSimulator" \
  -Dexec.classpathScope=test \
  -Dbootstrap.servers="$BOOTSTRAP" \
  -DclienteId="$CLIENTE_ID" \
  -Dnombre="$NOMBRE" \
  -Did="$ID"

if [ $? -ne 0 ]; then
  echo "[ERROR] Falló el envío del evento."
  exit 1
fi

echo ""
echo "Esperando 5s para que el consumer procese el evento..."
sleep 5

echo ""
echo "========================================"
echo " Verificando en PostgreSQL (clientes_mirror)..."
echo "========================================"
RESULT=$(PGPASSWORD="$DB_PASS" psql \
  -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -d "$DB_NAME" -t -A \
  -c "SELECT cliente_id, nombre, estado FROM clientes_mirror WHERE cliente_id = '$CLIENTE_ID';" 2>/dev/null)

if [ -z "$RESULT" ]; then
  echo "[FAIL] El cliente '$CLIENTE_ID' NO aparece en clientes_mirror."
  exit 1
else
  echo "[PASS] Cliente sincronizado correctamente:"
  echo "  $RESULT"
fi
