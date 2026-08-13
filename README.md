# BioTrace

![CI](https://github.com/SrMartiinii/biotrace-api/actions/workflows/ci.yml/badge.svg)

Sistema de detección automática de valores críticos en resultados de laboratorio.

## El problema

Cuando a un paciente se le hace una analítica, la mayoría de valores son normales.
Pero algunos pueden estar tan fuera de rango que suponen un riesgo vital —un potasio
disparado puede provocar una arritmia mortal en cuestión de horas.

Esos resultados llegan mezclados con cientos de analíticas más. Alguien tiene que
detectar que ese valor concreto, de ese paciente concreto, es urgente. Si nadie lo ve
a tiempo, se pierde tiempo que a veces no hay.

BioTrace revisa cada resultado automáticamente contra los rangos configurados para
esa prueba y genera una alerta cuando corresponde, clasificada por gravedad. El
personal ve directamente qué está pendiente de revisar y qué ya se ha atendido.

## Stack

- Java 21 · Spring Boot 4.1
- Spring Data JPA · Hibernate · MySQL 8.4
- Spring Security 7 · JWT (jjwt)
- JUnit 5 · Mockito · AssertJ · H2 (tests)
- Maven · Docker · GitHub Actions

## Puesta en marcha

Requisitos: Docker.

```bash
docker compose up -d
```

Levanta la base de datos y la aplicación. La API queda en `http://localhost:8080`.

Para desarrollar sin contenedor, con Java 21 instalado:

```bash
docker compose up -d db
./mvnw spring-boot:run
```

### Probar la API

En `postman/` hay una colección lista para importar. Ejecuta primero `Login` —
guarda el token automáticamente para el resto de peticiones.

### Configuración

Las credenciales se leen de variables de entorno, con valores por defecto para
desarrollo local. Copia `.env.example` a `.env` y ajusta los valores:

| Variable | Por defecto | Descripción |
|---|---|---|
| `DB_HOST` | `localhost` | Host de MySQL |
| `DB_PORT` | `3306` | Puerto de MySQL |
| `DB_NAME` | `biotrace` | Nombre de la base de datos |
| `DB_USER` | `root` | Usuario |
| `DB_PASSWORD` | `biotrace` | Contraseña |
| `JWT_SECRET` | *(clave de desarrollo)* | Clave de firma de tokens |
| `JWT_EXPIRATION` | `86400000` | Validez del token en ms (24h) |

En producción, `JWT_SECRET` y `DB_PASSWORD` deben definirse siempre por entorno.

## Modelo de datos

- **Patient** — paciente identificado por su número de historia clínica
- **TestType** — tipo de prueba con sus rangos de referencia y umbrales críticos
- **LabResult** — resultado medido para un paciente y una prueba
- **Alert** — aviso generado cuando un resultado cae fuera de rango
- **User** — usuario del sistema, con rol `STAFF` o `ADMIN`

Los rangos viven en base de datos, no en el código: cada laboratorio puede ajustar
sus propios criterios sin recompilar.

## Lógica de detección

Al registrar un resultado, el sistema compara su valor con los rangos de su tipo de
prueba y asigna una gravedad:

| Condición | Gravedad |
|---|---|
| Dentro del rango de referencia | *(sin alerta)* |
| Bajo el mínimo de referencia | `LOW` |
| Sobre el máximo de referencia | `HIGH` |
| Fuera de los umbrales críticos | `CRITICAL` |

Los umbrales críticos se comprueban **antes** que el rango de referencia: un valor
crítico también está fuera del rango normal, y evaluarlo al revés lo degradaría a
`HIGH`, enterrándolo bajo alertas menos graves.

El resultado y su alerta se guardan en una única transacción: registrar un valor
crítico sin generar su aviso sería peor que no registrarlo.

## Endpoints

Todas las rutas requieren un token JWT salvo `/api/auth/**`.

### Autenticación
| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/auth/register` | Alta de usuario |
| POST | `/api/auth/login` | Obtener token |

### Pacientes
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/patients` | Listar |
| GET | `/api/patients/{id}` | Consultar uno |
| POST | `/api/patients` | Crear |

### Tipos de prueba *(requiere rol ADMIN)*
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/test-types` | Listar |
| POST | `/api/test-types` | Crear con sus rangos |

### Resultados
| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/lab-results` | Registrar y evaluar |
| GET | `/api/lab-results/patient/{id}` | Histórico de un paciente |

### Alertas
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/alerts/pending` | Pendientes, por gravedad |
| PATCH | `/api/alerts/{id}/status?status=REVIEWED` | Marcar como atendida |

## Tests

```bash
./mvnw verify
```

Los tests unitarios se centran en `AlertService`, donde vive la decisión clínica:
casos normales, cada nivel de gravedad, valores límite exactos del rango y pruebas
sin umbrales críticos definidos. La carga del contexto se verifica contra H2 en
memoria, sin necesidad de MySQL.

Cada push a `main` ejecuta el pipeline de CI con estos mismos tests.

## Estado

Backend funcional. Pendiente: frontend en React.