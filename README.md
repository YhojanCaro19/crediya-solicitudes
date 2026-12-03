# CrediYa · Microservicio SOLICITUDES

Microservicio reactivo (**Spring WebFlux**) con **arquitectura hexagonal**. Implementa:

| HU | Endpoint | Rol |
|----|----------|-----|
| HU-2 Registrar solicitud de préstamo | `POST /api/v1/solicitud` | CLIENTE (solo a su propio nombre) |
| HU-4 Listado para revisión manual | `GET /api/v1/solicitud` | ASESOR |
| Catálogo | `GET /api/v1/tipos-prestamo` | Cualquier usuario con sesión |

## HU-2 · Registrar solicitud
Cuerpo de la petición:
```json
{ "documento_identidad": "1037654321", "monto": 5000000, "plazo": 24, "id_tipo_prestamo": 1 }
```
- El `email` se toma del **token**: el cliente no puede suplantar a otro. Si el documento no es el suyo, la respuesta es `403`.
- Se valida que el tipo de préstamo **exista** y que el monto esté dentro de su rango.
- La solicitud queda en estado **"Pendiente de revisión"**.
- El guardado es reactivo y transaccional (`TransactionalOperator`).

## HU-4 · Listado para revisión
`GET /api/v1/solicitud?estado=RECHAZADA&email=juan@correo.com&id_tipo_prestamo=1&pagina=0&tamano=10`
- Si no se envía `estado`, devuelve los tres estados que necesitan revisión: Pendiente de revisión, Rechazada y Revisión manual.
- Es **paginado**: `pagina` empieza en 0 y `tamano` va de 1 a 50.
- Devuelve `monto, plazo, email, nombre, tipo_prestamo, tasa_interes, estado_solicitud, salario_base, deuda_total_mensual_solicitudes_aprobadas`.
- `nombre` y `salario_base` se piden al microservicio **AUTENTICACION** con `WebClient`, reenviando el token del asesor.
- La deuda mensual es la suma de las cuotas de los préstamos **aprobados** de cada persona, con la fórmula de amortización:

  `Cuota = P · i · (1+i)^n / ((1+i)^n − 1)`, donde P = monto, i = tasa mensual y n = plazo en meses.

## Modelo de datos (3FN)
`estados (id_estado, nombre, descripcion)` · `tipo_prestamo (id_tipo_prestamo, nombre, monto_minimo, monto_maximo, tasa_interes, validacion_automatica)` · `solicitud (id_solicitud, monto, plazo, email, documento_identidad, id_estado FK, id_tipo_prestamo FK, fecha_creacion)`

Tipos de préstamo iniciales: 1 LIBRE_INVERSION · 2 VEHICULO · 3 VIVIENDA · 4 EDUCACION.

## Ejecutar
```bash
./gradlew test
docker compose up -d --build   # desde la carpeta raíz CrediYa
```
- Swagger: http://localhost:8091/swagger-ui.html. Haga login en AUTENTICACION y pegue el token en **Authorize**.

## Variables de entorno
`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET` (el **mismo** de AUTENTICACION), `AUTENTICACION_URL` (en Docker: `http://autenticacion:8080`), `AUTENTICACION_TIMEOUT_MS`.

## Calidad
Cobertura JaCoCo ≈ **99 %** de líneas · SonarLint · CI en `.github/workflows/ci.yml`.
