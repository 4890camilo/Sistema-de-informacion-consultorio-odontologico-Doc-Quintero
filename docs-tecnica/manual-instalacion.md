# Manual de Instalación y Despliegue
## Sistema de Información - Consultorio Odontológico Doc Quintero

Este manual explica cómo poner en marcha el sistema en un equipo local y cómo desplegarlo en la nube (MongoDB Atlas + Render). Cada paso indica el comando exacto y cómo comprobar que funcionó.

---

## 1. Despliegue local

### 1.1. Requisitos previos

| Componente | Versión | Comprobar con |
|---|---|---|
| JDK | 17 o superior | `java -version` |
| Node.js y npm | Node 18 o superior | `node -v` y `npm -v` |
| MongoDB Community Server | 6.0 o superior, puerto `27017` | `mongosh --eval "db.version()"` |
| Git | cualquiera reciente | `git --version` |

Maven no hace falta instalarlo: el proyecto trae el *wrapper* (`mvnw` / `mvnw.cmd`).

### 1.2. Obtener el código

```bash
git clone https://github.com/4890camilo/Sistema-de-informacion-consultorio-odontologico-Doc-Quintero.git
cd Sistema-de-informacion-consultorio-odontologico-Doc-Quintero
```

El backend está en la raíz del repositorio y el frontend en la carpeta `doc-quintero-frontend/`.

### 1.3. Base de datos

1. Inicie el servicio de MongoDB.
2. Cree las colecciones, los índices y el administrador inicial:
   ```bash
   mongosh mongodb://localhost:27017/docquintero database/init-mongo.js
   ```
3. Resultado: se crea el usuario **`admin@docquintero.com`** con contraseña **`Admin123!`** en la colección `users` (la que lee la aplicación). **Cambie esa contraseña después del primer ingreso** desde *Usuarios > Editar*.

### 1.4. Variables de entorno (obligatorias)

El backend **no arranca** sin `JWT_SECRET` y `ENCRYPTION_KEY`. Los secretos nunca se escriben en el repositorio; el archivo [`.env.example`](../.env.example) sirve de plantilla.

| Variable | Obligatoria | Uso |
|---|---|---|
| `JWT_SECRET` | Sí | Firma de los tokens de sesión (JWT). Mínimo 32 caracteres. |
| `ENCRYPTION_KEY` | Sí | Clave AES-256-GCM para cifrar los datos clínicos (anamnesis, evoluciones y archivos adjuntos). Mínimo 32 caracteres. **Si se pierde, los datos cifrados no se pueden recuperar.** |
| `SPRING_DATA_MONGODB_URI` | No | Por defecto `mongodb://localhost:27017/docquintero`. |
| `CORS_ALLOWED_ORIGINS` | No | Orígenes del frontend que pueden llamar a la API, separados por coma. Por defecto `http://localhost:4200,https://doc-quintero-frontend.onrender.com`. |
| `LEGACY_ENCRYPTION_KEY` | No | Solo si la base tiene historias cifradas con la versión anterior (AES/ECB, prefijo `ENC:`). Al arrancar, el sistema las vuelve a cifrar todas con GCM (ver sección 1.7). |
| `APP_ZONA_HORARIA` | No | Zona horaria del consultorio para "ahora" y "hoy" (citas en el pasado, reportes del día). Por defecto `America/Bogota`. Necesaria porque Render corre en UTC. |
| `JWT_EXPIRATION_MS` | No | Duración de la sesión. Por defecto 86 400 000 ms (24 horas). |

Genere cada secreto con:
```bash
openssl rand -base64 48
```

Defínalas en la misma terminal donde va a iniciar el backend:

**Windows (PowerShell)**
```powershell
$env:JWT_SECRET="pegar-aqui-el-secreto-generado"
$env:ENCRYPTION_KEY="pegar-aqui-otra-clave-generada"
```

**Linux / macOS**
```bash
export JWT_SECRET="pegar-aqui-el-secreto-generado"
export ENCRYPTION_KEY="pegar-aqui-otra-clave-generada"
```

### 1.5. Backend (Spring Boot)

```bash
./mvnw spring-boot:run        # Linux / macOS
.\mvnw.cmd spring-boot:run    # Windows
```

Compruebe que funciona:
* API: `http://localhost:8080/api`
* Documentación interactiva (Swagger): `http://localhost:8080/swagger-ui.html`

### 1.6. Frontend (Angular)

```bash
cd doc-quintero-frontend
npm install
npm start
```

Abra `http://localhost:4200` e ingrese con el administrador inicial.

**¿A qué backend se conecta el frontend?** Lo define la carpeta `doc-quintero-frontend/src/environments/`:

| Archivo | Cuándo se usa | `apiUrl` |
|---|---|---|
| `environment.development.ts` | `npm start` / `ng serve` (desarrollo) | `http://localhost:8080/api` |
| `environment.ts` | `npm run build` (despliegue) | `https://doc-quintero-backend.onrender.com/api` |

Angular reemplaza un archivo por el otro automáticamente (`fileReplacements` en `angular.json`). Para desplegar contra otro backend, cambie solo `apiUrl` en `environment.ts`.

### 1.7. Migrar datos cifrados con la versión anterior

Las versiones anteriores a noviembre de 2026 cifraban con AES/ECB y, si no se configuraba `ENCRYPTION_KEY`, usaban una clave escrita en el código. Esa clave es pública en el historial del repositorio, así que esos datos se deben volver a cifrar:

1. Defina `ENCRYPTION_KEY` con una clave **nueva** y `LEGACY_ENCRYPTION_KEY` con la clave anterior. Si nunca configuró una, la anterior era el valor por defecto de `EncryptionService` en el commit `bb608f4`.
2. Inicie el backend. En el registro aparecerá `Migración de cifrado: N historias clínicas pasaron de AES/ECB a AES-256-GCM`.
3. Cuando N sea 0 en un reinicio, **elimine `LEGACY_ENCRYPTION_KEY`** de la configuración.

Al arrancar, el sistema también asocia a su historia clínica los odontogramas que se guardaron con el id del paciente (versiones anteriores del frontend).

### 1.8. Pruebas automatizadas

Con MongoDB en ejecución:
```bash
./mvnw test
```
Las pruebas usan la base `docquintero_test` y sus propias claves de prueba (`src/test/resources/application.properties`); no tocan la base de trabajo. El informe de cobertura queda en `target/site/jacoco/index.html`.

---

## 2. Despliegue en la nube

### 2.1. Base de datos en MongoDB Atlas
1. Cree una cuenta en [mongodb.com/atlas](https://www.mongodb.com/atlas/database) y un **Cluster M0 (gratuito)**.
2. En **Database Access**, cree un usuario de base de datos con contraseña.
3. En **Network Access**, permita las IP desde las que se conectará Render. Si usa `0.0.0.0/0`, la contraseña del usuario de base de datos debe ser larga y aleatoria.
4. En **Connect > Drivers**, copie la cadena de conexión:
   `mongodb+srv://USUARIO:CONTRASEÑA@cluster0.xxxxx.mongodb.net/docquintero?retryWrites=true&w=majority`
5. Ejecute `database/init-mongo.js` contra esa cadena para crear el administrador inicial:
   ```bash
   mongosh "CADENA_DE_CONEXION" database/init-mongo.js
   ```

### 2.2. Backend en Render
1. En [render.com](https://render.com), cree un **Web Service** conectado a este repositorio. El archivo `render.yaml` y el `Dockerfile` ya traen la configuración.
2. En **Environment**, defina: `SPRING_DATA_MONGODB_URI`, `JWT_SECRET`, `ENCRYPTION_KEY` y, si el frontend tiene otra URL, `CORS_ALLOWED_ORIGINS`.
3. Despliegue y compruebe `https://SU-SERVICIO.onrender.com/swagger-ui.html`.

### 2.3. Frontend en Render (Static Site)
1. Cree un **Static Site** con directorio raíz `doc-quintero-frontend`.
2. Build Command: `npm install && npm run build`. Publish Directory: `dist/doc-quintero-frontend/browser`.
3. Si la URL del backend no es `https://doc-quintero-backend.onrender.com`, cámbiela en `src/environments/environment.ts` antes de desplegar.
4. Agregue la URL pública del frontend a `CORS_ALLOWED_ORIGINS` del backend.
5. Configure una regla de reescritura `/*` → `/index.html` para que las rutas de Angular funcionen al recargar la página.

---

## 3. Solución de problemas

| Síntoma | Causa probable | Solución |
|---|---|---|
| El backend se detiene al iniciar con `ENCRYPTION_KEY no está configurada…` o `JWT_SECRET no está configurado…` | Falta la variable o tiene menos de 32 caracteres | Defina ambas variables (sección 1.4) en la misma terminal. |
| `Connection refused` a `localhost:27017` | MongoDB no está en ejecución | Inicie el servicio de MongoDB. |
| El login responde "Credenciales inválidas" con el administrador inicial | No se ejecutó `init-mongo.js`, o se ejecutó contra otra base | Ejecute el script contra la misma URI que usa el backend. |
| El navegador muestra un error de **CORS** | La URL del frontend no está en `CORS_ALLOWED_ORIGINS` | Agréguela y reinicie el backend. |
| El frontend local muestra datos de la nube | Se está usando un *build* de producción | Use `npm start`, que toma `environment.development.ts`. |
| `No fue posible descifrar el dato` | `ENCRYPTION_KEY` distinta a la usada al guardar | Use la clave original. Para datos del formato anterior (`ENC:`), defina `LEGACY_ENCRYPTION_KEY`. |
| Subir un archivo responde 413 | El archivo supera 10 MB | Reduzca el archivo; el límite está en `spring.servlet.multipart.max-file-size`. |
