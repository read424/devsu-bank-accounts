# Bank Accounts

Microservicio REST para la gestión de cuentas bancarias y movimientos. Forma parte del sistema de seguimiento financiero Devsu y es responsable del ciclo de vida de las cuentas: creación, consulta, actualización y baja lógica, así como el registro de depósitos y retiros. Consume eventos de dominio desde Apache Kafka para mantener un espejo local de clientes sincronizado con `customerservice`. El reporte de estado de cuenta incluye caché distribuida con Redis con expiración de 4 horas e invalidación automática al registrar nuevos movimientos.

---

## Tecnologías

- Java 21
- Spring Boot 3
- Spring Data JPA + Hibernate
- Flyway (migraciones de base de datos)
- Apache Kafka (consumidor de eventos de cliente)
- Redis (caché del reporte de estado de cuenta)
- PostgreSQL 15
- Testcontainers (pruebas de integración)
- Karate DSL (pruebas funcionales de API)
- Docker / Docker Compose

---

## Arquitectura

El servicio sigue los principios de **Arquitectura Hexagonal (Ports & Adapters)**:

```
src/main/java/com/devsu/bank_accounts/
├── domain/
│   ├── model/              # Entidades de dominio (Account, Movement)
│   └── service/            # Lógica de negocio (AccountService, MovementService, ReportService)
├── application/
│   ├── ports/
│   │   ├── input/          # Casos de uso (AccountServiceUseCase, MovementServiceUseCase)
│   │   └── output/         # Puertos de salida (repositorios, caché)
│   └── dto/                # DTOs internos de aplicación
└── infrastructure/
    └── adapters/
        ├── inbound/
        │   └── rest/       # Controladores HTTP, DTOs, mappers
        └── outbound/
            ├── persistence/ # Adaptadores JPA, entidades, repositorios
            ├── messaging/   # Consumidor Kafka (sincronización de clientes)
            └── cache/       # Adaptador Redis (invalidación de caché)
```

### Sincronización de clientes via Kafka

El servicio escucha el topic `customer-events` publicado por `customerservice`. Al recibir un evento `CUSTOMER_CREATED` o `CUSTOMER_UPDATED`, actualiza la tabla local `clientes_mirror`. Esto permite validar la existencia del cliente al crear una cuenta sin realizar llamadas síncronas entre microservicios.

### Caché del reporte de estado de cuenta

El endpoint `/api/reportes` almacena en Redis los resultados paginados con clave `account-report::{clienteCode}:{fechaInicio}:{fechaFin}:{page}:{size}` y TTL de 4 horas. Al registrar o modificar un movimiento, se invalidan todas las entradas de caché correspondientes al cliente afectado mediante el patrón `account-report::{clienteCode}*`.

---

## Requisitos previos

| Herramienta    | Version minima |
|----------------|----------------|
| JDK            | 21             |
| Maven          | 3.9            |
| Docker         | 24             |
| Docker Compose | 2.20           |

---

## Variables de entorno

| Variable                  | Descripcion                              | Valor por defecto                                |
|---------------------------|------------------------------------------|--------------------------------------------------|
| `DB_URL`                  | URL JDBC de la base de datos             | `jdbc:postgresql://localhost:5432/bank_accounts` |
| `DB_USERNAME`             | Usuario de la base de datos              | `postgres`                                       |
| `DB_PASSWORD`             | Contrasena de la base de datos           | `12345`                                          |
| `KAFKA_BOOTSTRAP_SERVERS` | Direccion del broker Kafka               | `localhost:9092`                                 |
| `REDIS_HOST`              | Host del servidor Redis                  | `localhost`                                      |
| `REDIS_PORT`              | Puerto del servidor Redis                | `6379`                                           |

Los valores por defecto permiten ejecutar el servicio en local sin configuracion adicional, siempre que PostgreSQL, Kafka y Redis esten disponibles en esos puertos.

---

## Despliegue con Docker Compose

El archivo `docker-compose.yaml` se encuentra en la raiz del repositorio (`devsu-customers/`) y levanta todos los servicios del sistema: PostgreSQL, Kafka, Redis, `customerservice` y `bank-accounts`.

### Pasos

**1. Construir e iniciar todos los servicios**

```bash
cd devsu-customers
docker compose up --build -d
```

**2. Verificar que los contenedores esten corriendo**

```bash
docker compose ps
```

Todos los servicios deben mostrar estado `healthy` o `running`. El orden de arranque esta garantizado por `depends_on` con healthchecks: PostgreSQL, Kafka y Redis deben estar listos antes de que inicien los microservicios.

**3. Verificar los logs del microservicio**

```bash
docker compose logs -f bank-accounts
```

Flyway ejecuta automaticamente las migraciones al arrancar. Se espera ver en los logs:

```
Successfully applied 2 migrations to schema "public"
Started Application in X seconds
```

**4. Detener los servicios**

```bash
docker compose down
```

Para eliminar tambien los volumenes de datos:

```bash
docker compose down -v
```

### Notas sobre la base de datos

El script `init-db.sql` es ejecutado por PostgreSQL en el primer arranque y crea las bases de datos `customer_db` y `bank_accounts` si no existen. Las tablas y sus indices son gestionados exclusivamente por Flyway. El esquema completo tambien esta disponible en el archivo `BaseDatos.sql` en la raiz del proyecto.

---

## Ejecucion en local (sin Docker)

Requiere PostgreSQL corriendo en `localhost:5432` con la base de datos `bank_accounts` creada, Kafka en `localhost:9092` y Redis en `localhost:6379`.

```bash
./mvnw spring-boot:run
```

El servicio queda disponible en `http://localhost:8091/api`.

---

## Pruebas

El proyecto cuenta con tres niveles de prueba que se ejecutan todos con un unico comando:

```bash
./mvnw test
```

### Pruebas unitarias

Validan la logica de negocio de los servicios de dominio en aislamiento usando Mockito. Cubren los casos de creacion, busqueda, actualizacion y baja logica de cuentas y movimientos, incluyendo escenarios de error (cliente inexistente, saldo insuficiente, operacion duplicada, cuenta inactiva).

### Pruebas de integracion

- **`CustomerKafkaIntegrationTest`**: valida que el consumidor Kafka sincroniza correctamente los eventos de cliente en la tabla `clientes_mirror`.
- **`ReportCacheIntegrationTest`**: valida el comportamiento de la caché Redis: almacenamiento en la primera consulta, recuperacion desde caché en la segunda, invalidación al registrar un movimiento y repoblado posterior.

Ambas pruebas utilizan Testcontainers (PostgreSQL + Kafka + Redis) para levantar infraestructura real sin dependencias externas.

### Pruebas funcionales de API — `AccountKarateTest`

Validan los endpoints REST de extremo a extremo usando Karate DSL. El contexto Spring Boot completo se levanta con Testcontainers en el puerto `8091` durante la ejecucion de las pruebas. Se cubren los escenarios:

- **Cuentas** (10 escenarios): creacion con datos validos, errores de validacion, cliente inexistente, listado, busqueda por numero, actualizacion, baja logica y doble baja.
- **Movimientos** (9 escenarios): deposito, retiro, saldo insuficiente, operacion duplicada, validacion de campos, listado, busqueda por ID, actualizacion.
- **Reportes** (6 escenarios): paginacion por defecto, tamano de pagina personalizado, rango de fechas, parametro requerido ausente, cliente inexistente, orden descendente por fecha.

### Resultado esperado

```
Tests run: 41, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

---

## Endpoints de la API

Base URL: `http://localhost:8091/api`

| Metodo   | Ruta                          | Descripcion                              | HTTP Response |
|----------|-------------------------------|------------------------------------------|---------------|
| `POST`   | `/api/cuentas`                | Crear cuenta                             | 201           |
| `GET`    | `/api/cuentas`                | Listar cuentas (opcional: ?clienteCode)  | 200           |
| `GET`    | `/api/cuentas/{numeroCuenta}` | Obtener cuenta por numero                | 200           |
| `PUT`    | `/api/cuentas/{numeroCuenta}` | Actualizar cuenta                        | 200           |
| `DELETE` | `/api/cuentas/{numeroCuenta}` | Baja logica de la cuenta                 | 204           |
| `POST`   | `/api/movimientos`            | Registrar movimiento                     | 201           |
| `GET`    | `/api/movimientos`            | Listar movimientos                       | 200           |
| `GET`    | `/api/movimientos/{id}`       | Obtener movimiento por ID                | 200           |
| `PUT`    | `/api/movimientos/{id}`       | Actualizar movimiento                    | 200           |
| `GET`    | `/api/reportes`               | Reporte de estado de cuenta paginado     | 200           |

La coleccion Postman con ejemplos de request y tests automatizados se encuentra en `bank-accounts.postman_collection.json`. Importarla en Postman y ajustar la variable `baseUrl` segun el entorno.

---

## Esquema de base de datos

Las migraciones se encuentran en `src/main/resources/db/migration/`. El esquema completo tambien esta disponible como script independiente en `BaseDatos.sql`.

- **`V1__create_tables.sql`**: define las tres tablas principales con sus restricciones e indices:
  - `clientes_mirror`: espejo local de clientes sincronizado desde `customerservice` via Kafka. La clave primaria se asigna manualmente (sin `SERIAL`) ya que el valor proviene del evento.
  - `cuentas`: cuentas bancarias asociadas a un cliente del espejo. El campo `numero_cuenta` se genera en la capa de aplicacion.
  - `movimientos`: registros de depositos y retiros. El campo `code_operation` garantiza idempotencia.
- **`V2__add_movement_columns.sql`**: agrega los campos `code_operation` (unicidad para idempotencia) y `saldo_inicial` (saldo antes del movimiento) a la tabla `movimientos`.

Todas las tablas incluyen columnas de auditoria `created_at` y `updated_at` gestionadas automaticamente por JPA Auditing (`@CreatedDate`, `@LastModifiedDate`).
