# Manual de Instalación y Despliegue
## Sistema de Información - Consultorio Odontológico Doc Quintero

Este manual explica cómo instalar el sistema en el servidor local del consultorio (despliegue on-premise del Anexo 10), cómo ejecutarlo en un equipo de desarrollo y cómo desplegar la versión de evaluación en Render. Cada paso indica el comando exacto y cómo comprobar que funcionó.

---

## 1. Componentes y estructura

| Componente | Versión | Carpeta |
|---|---|---|
| Backend Spring Boot (API REST) | Spring Boot 3.2, Java 17 | `producto/backend/` |
| Frontend Angular (SPA) | Angular 21, Node.js 20 | `producto/frontend/` |
| Base de datos | MongoDB 6.0 o superior (Community) | scripts en `producto/database/` |
| Cifrado de campos | MongoDB CSFLE explícito (libmongocrypt, `mongodb-crypt` 1.8) | `producto/backend/.../config/CsfleConfig.java` |
| Servidor web del frontend (on-premise) | Nginx 1.27 | `producto/frontend/nginx.conf` |

Maven no hace falta instalarlo: el repositorio trae el *wrapper* (`mvnw` / `mvnw.cmd`) y un `pom.xml` agregador en la raíz, así que los comandos se ejecutan desde la raíz del repositorio.

```bash
git clone https://github.com/4890camilo/Sistema-de-informacion-consultorio-odontologico-Doc-Quintero.git
cd Sistema-de-informacion-consultorio-odontologico-Doc-Quintero
```

---

## 2. Variables de entorno

El backend **no arranca** sin `JWT_SECRET` y `ENCRYPTION_KEY`. Los secretos nunca se escriben en el repositorio; [`.env.example`](../../.env.example) sirve de plantilla.

| Variable | Obligatoria | Uso |
|---|---|---|
| `JWT_SECRET` | Sí | Firma de los tokens de sesión (JWT). Mínimo 32 caracteres. |
| `ENCRYPTION_KEY` | Sí | Se deriva de ella la **clave maestra de CSFLE** (96 bytes), que protege la clave de datos guardada en la colección `__keyVault`. Mínimo 32 caracteres. **Si se pierde, los datos cifrados no se pueden recuperar.** Guárdela fuera del servidor (gestor de contraseñas o sobre sellado). |
| `SPRING_DATA_MONGODB_URI` | No | Por defecto `mongodb://localhost:27017/docquintero`. |
| `CORS_ALLOWED_ORIGINS` | No | Orígenes del frontend que pueden llamar a la API, separados por coma. Por defecto `http://localhost:4200,https://doc-quintero-frontend.onrender.com`. En el despliegue on-premise no hace falta: Nginx sirve el frontend y la API en el mismo origen. |
| `LEGACY_ENCRYPTION_KEY` | No | Solo para migrar datos guardados por versiones anteriores (sección 6). |
| `APP_ZONA_HORARIA` | No | Zona horaria del consultorio para "ahora" y "hoy". Por defecto `America/Bogota`. |
| `JWT_EXPIRATION_MS` | No | Duración máxima del token. Por defecto 86 400 000 ms (24 horas). Además, el frontend cierra la sesión tras 30 minutos sin actividad (HU-002). |

Genere cada secreto con `openssl rand -base64 48`, o en PowerShell:

```powershell
$b = New-Object byte[] 48; [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b); [Convert]::ToBase64String($b)
```

---

## 3. Despliegue local en el consultorio (on-premise, Anexo 10)

Arquitectura: un servidor local en la red del consultorio con tres contenedores.

| Contenedor | Puerto | Función |
|---|---|---|
| `frontend` (Nginx) | 80 | Sirve la SPA de Angular y reenvía `/api` al backend |
| `backend` (Spring Boot) | 8080 | API REST con Spring Security, filtro JWT, filtro anti-inyección NoSQL, BCrypt y CSFLE |
| `mongo` (MongoDB 8) | 27017, **solo red interna** | Base de datos, accesible únicamente desde el backend |

Los equipos de recepción, consultorio y administración entran con Chrome o Edge a `http://IP-DEL-SERVIDOR`.

### 3.1. Requisitos
* Docker Desktop (Windows) o Docker Engine con Compose (Linux).
* Un disco externo para los respaldos.

### 3.2. Instalación
1. Copie `.env.example` como `.env` en la raíz del repositorio y ponga `JWT_SECRET` y `ENCRYPTION_KEY` (sección 2).
2. Construya e inicie los contenedores:
   ```bash
   docker compose up -d --build
   ```
3. Compruebe:
   * `docker compose ps` muestra `mongo`, `backend` y `frontend` en estado *running*.
   * `docker compose logs backend` termina con `Started DocQuinteroBackendApplication`.
   * `http://localhost` muestra la pantalla de inicio de sesión.
4. La primera vez, MongoDB ejecuta `producto/database/init-mongo.js`: crea las colecciones del Anexo 8, sus índices y el administrador **`admin@docquintero.com`** con contraseña **`Admin123!`**. **Cambie esa contraseña después del primer ingreso** en *Usuarios > Editar*.
5. Configure el horario de atención de cada odontólogo en *Usuarios > Horario*. Mientras no lo haga, se aplica el horario por defecto: lunes a viernes de 8:00 a 12:00 y de 14:00 a 18:00, y sábados de 8:00 a 12:00.

### 3.3. Respaldos (disco externo)
```powershell
.\scripts\respaldo-mongo.ps1 -Destino "E:\respaldos-docquintero"
```
Crea `docquintero-AAAAMMDD-HHMM.archive.gz` en el disco externo y conserva los 8 más recientes. Para programarlo cada semana (viernes, 19:00):
```powershell
schtasks /Create /SC WEEKLY /D FRI /ST 19:00 /TN "Respaldo Doc Quintero" /TR "powershell -ExecutionPolicy Bypass -File C:\docquintero\scripts\respaldo-mongo.ps1 -Destino E:\respaldos-docquintero"
```
**Prueba de recuperación:** `.\scripts\restaurar-mongo.ps1 -Archivo "E:\respaldos-docquintero\docquintero-....archive.gz"`. Los datos clínicos siguen cifrados dentro del respaldo: para restaurarlos hace falta la misma `ENCRYPTION_KEY`. En Linux use `scripts/respaldo-mongo.sh`.

### 3.4. Actualizar a una nueva versión
```bash
git pull
docker compose up -d --build
```
Los datos se conservan en el volumen `mongo-data`.

---

## 4. Ejecución en un equipo de desarrollo (sin Docker)

Requisitos: JDK 17, Node.js 20 y MongoDB 6+ en `localhost:27017`.

1. Base de datos (opcional; el backend crea los índices al arrancar):
   ```bash
   mongosh mongodb://localhost:27017/docquintero producto/database/init-mongo.js
   ```
2. Backend, en una terminal con las variables de la sección 2:
   ```powershell
   $env:JWT_SECRET="..."; $env:ENCRYPTION_KEY="..."
   .\mvnw.cmd -pl producto/backend spring-boot:run
   ```
   API en `http://localhost:8080/api` y Swagger en `http://localhost:8080/swagger-ui.html`.
3. Frontend:
   ```bash
   cd producto/frontend
   npm install
   npm start
   ```
   Abra `http://localhost:4200`.

**¿A qué backend se conecta el frontend?** Lo define `producto/frontend/src/environments/`:

| Archivo | Cuándo se usa | `apiUrl` |
|---|---|---|
| `environment.development.ts` | `npm start` (desarrollo) | `http://localhost:8080/api` |
| `environment.onpremise.ts` | `ng build --configuration onpremise` (imagen Nginx del consultorio) | `/api` (mismo servidor) |
| `environment.ts` | `npm run build` (Render) | `https://doc-quintero-backend.onrender.com/api` |

---

## 5. Pruebas automatizadas (Anexo 17.4)

Con MongoDB en ejecución, desde la raíz del repositorio:

| Fase | Comando |
|---|---|
| Unitarias, integración y cobertura | `./mvnw.cmd clean verify` y luego `./mvnw.cmd surefire-report:report-only -pl producto/backend` |
| Rendimiento | `jmeter -n -t pruebas/rendimiento/plan_pruebas_docquintero.jmx -JHOST=localhost -JPORT=8080 -JPROTOCOL=http -JEMAIL=... -JPASSWORD=... -JPACIENTE_ID=... -l resultados.jtl -e -o reporte-jmeter/` |
| Dependencias del backend | `./mvnw.cmd -pl producto/backend dependency-check:check` |
| Dependencias del frontend | `cd producto/frontend && npm audit --json > npm_audit_frontend.json` |
| Análisis dinámico | `docker run --rm -v $(pwd)/zap:/zap/wrk:rw -t ghcr.io/zaproxy/zaproxy:stable zap-baseline.py -t https://doc-quintero-backend.onrender.com -r zap-report.html -J zap-report.json` |

Las pruebas usan la base `docquintero_test` y sus propias claves (`producto/backend/src/test/resources/application.properties`); no tocan la base de trabajo. La cobertura queda en `producto/backend/target/site/jacoco/index.html`.

---

## 6. Migración de datos de versiones anteriores

Al arrancar, el backend pasa automáticamente los datos guardados por versiones anteriores al modelo de documentos del Anexo 8 y los cifra con CSFLE:

| Antes | Ahora |
|---|---|
| `citas`, `historias_clinicas`, `evoluciones` | `appointments`, `clinical_records`, `clinical_evolutions` |
| `horarios_atencion` | `users.professional.working_hours` |
| `odontogramas`, `periodontogramas`, `planes_tratamiento`, `documentos`, `documentos_clinicos` | `odontogram_versions`, `periodontograms`, `treatment_plans`, `documents`, `clinical_documents` |
| Campos de `users` y `patients` en camelCase | Campos del Anexo 8 en snake_case (`full_name`, `password_hash`, `role`, `document_number`, ...) |
| Campos cifrados por la aplicación (`ENC2:` / `ENC:`) y archivos AES-GCM | Campos y archivos cifrados con MongoDB CSFLE |

Las colecciones antiguas no se borran: quedan como `<nombre>_premigracion`. En el registro aparece `Migración al modelo del Anexo 8 con CSFLE: {...}`.

Si la base tiene datos de versiones anteriores a noviembre de 2026 (cifrado AES/ECB, prefijo `ENC:`), defina también `LEGACY_ENCRYPTION_KEY`. Si nunca configuró una clave propia, era `DocQuinteroSecretEncryptionKey2026!`, que es pública en el historial del repositorio. Cuando el registro ya no muestre migraciones, **elimine `LEGACY_ENCRYPTION_KEY`**.

---

## 7. Despliegue de evaluación en la nube (Render + MongoDB Atlas)

### 7.1. MongoDB Atlas
1. Cree un **Cluster M0 (gratuito)** en [mongodb.com/atlas](https://www.mongodb.com/atlas/database).
2. En **Database Access**, cree un usuario con contraseña. En **Network Access**, permita las IP de Render.
3. Copie la cadena de conexión: `mongodb+srv://USUARIO:CONTRASEÑA@cluster0.xxxxx.mongodb.net/docquintero?retryWrites=true&w=majority`.

El cifrado explícito de CSFLE funciona en el plan gratuito de Atlas: lo hace la aplicación y la clave de datos se guarda en la colección `__keyVault` de la misma base.

### 7.2. Backend (Web Service)
1. Cree un **Web Service** conectado al repositorio con entorno **Docker**. Use el `Dockerfile` de la raíz, que compila `producto/backend` (también está declarado en `render.yaml`).
2. En **Environment**, defina `SPRING_DATA_MONGODB_URI`, `JWT_SECRET`, `ENCRYPTION_KEY` y, si hay datos anteriores, `LEGACY_ENCRYPTION_KEY` (sección 6).
3. Compruebe `https://SU-SERVICIO.onrender.com/swagger-ui.html`.

### 7.3. Frontend (Static Site)
1. **Root Directory:** `producto/frontend`.
2. **Build Command:** `npm install && npm run build`. **Publish Directory:** `dist/doc-quintero-frontend/browser`.
3. Regla de reescritura `/*` → `/index.html`, para que las rutas de Angular funcionen al recargar la página.
4. Agregue la URL pública del frontend a `CORS_ALLOWED_ORIGINS` del backend si no es `https://doc-quintero-frontend.onrender.com`.

---

## 8. Solución de problemas

| Síntoma | Causa probable | Solución |
|---|---|---|
| El backend se detiene con `ENCRYPTION_KEY no está configurada…` o `Could not resolve placeholder 'JWT_SECRET'` | Falta la variable o tiene menos de 32 caracteres | Defina ambas variables (sección 2). |
| `not all keys requested were satisfied` | La colección `__keyVault` no corresponde a la base de los datos (se borró o se cambió de base) | Restaure la base completa desde un respaldo, incluida `__keyVault`. |
| `HMAC validation failure` al leer datos | `ENCRYPTION_KEY` distinta a la usada al cifrar | Use la clave original. |
| `Connection refused` a `localhost:27017` | MongoDB no está en ejecución | Inicie el servicio o `docker compose up -d mongo`. |
| El login responde "Credenciales inválidas" con el administrador inicial | No se ejecutó `init-mongo.js` o se ejecutó contra otra base | Ejecute el script contra la misma base que usa el backend. |
| Error de **CORS** en el navegador | La URL del frontend no está en `CORS_ALLOWED_ORIGINS` | Agréguela y reinicie el backend. |
| Una solicitud responde 400 "operadores de consulta no permitidos" | El cuerpo o los parámetros contienen claves `$` (filtro anti-inyección NoSQL) | Es el comportamiento esperado; envíe datos sin operadores de MongoDB. |
| Subir un archivo responde 413 | El archivo supera 10 MB | Reduzca el archivo. |
| La sesión se cierra sola | 30 minutos sin actividad (HU-002) | Inicie sesión de nuevo. |
