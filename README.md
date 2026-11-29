# 🦷 Sistema de Información - Consultorio Odontológico Doc Quintero

Sistema de información integral para la gestión administrativa y clínica del **Consultorio Odontológico Doc Quintero** (Proyecto de Grado - Ingeniería de Sistemas). Digitaliza y centraliza los procesos de agendamiento, historias clínicas, gestión de pacientes y reportes gerenciales del consultorio.

---

## 🌐 Sistema en Producción (Live)

| Servicio | URL |
|----------|-----|
| 🖥️ **Frontend (Interfaz de Usuario)** | [https://doc-quintero-frontend.onrender.com](https://doc-quintero-frontend.onrender.com) |
| ⚙️ **Backend API REST** | [https://doc-quintero-backend.onrender.com/api](https://doc-quintero-backend.onrender.com/api) |
| 📚 **Documentación Swagger UI** | [https://doc-quintero-backend.onrender.com/swagger-ui.html](https://doc-quintero-backend.onrender.com/swagger-ui.html) |
| 📄 **Especificación OpenAPI (JSON)** | [https://doc-quintero-backend.onrender.com/api-docs](https://doc-quintero-backend.onrender.com/api-docs) |

> ⚠️ **Nota:** El plan gratuito de Render entra en reposo por inactividad. La **primera petición** puede tardar entre **30 y 60 segundos** en responder mientras el servidor se reactiva. Las siguientes peticiones son inmediatas.

---

## 🔑 Credenciales de Acceso para Revisión

Por seguridad, las credenciales de acceso no se publican en el repositorio. Se entregan por correo institucional al jurado y al director.

---

## 🏗️ Arquitectura del Sistema


```
┌─────────────────────────────────────────────────────────┐
│                    CLIENTE (Navegador)                  │
│         Angular 21 SPA — Render Static Site             │
│    https://doc-quintero-frontend.onrender.com           │
└──────────────────────┬──────────────────────────────────┘
                       │ HTTPS / REST + JWT
┌──────────────────────▼──────────────────────────────────┐
│                   BACKEND API REST                       │
│       Spring Boot 3.2 · Java 17 — Render Web Service    │
│      https://doc-quintero-backend.onrender.com          │
└──────────────────────┬──────────────────────────────────┘
                       │ MongoDB Driver (SRV)
┌──────────────────────▼──────────────────────────────────┐
│                  BASE DE DATOS                           │
│         MongoDB Atlas — M0 Free Tier (Cloud)            │
│            Base de datos: docquintero                   │
└─────────────────────────────────────────────────────────┘
```

### Stack Tecnológico

| Capa | Tecnología | Versión |
|------|-----------|---------|
| Frontend | Angular | 21 |
| Backend | Spring Boot | 3.2.0 |
| Lenguaje | Java | 17 |
| Base de Datos | MongoDB Atlas | 6.0 |
| Seguridad | Spring Security + JWT (JJWT) | 0.11.5 |
| Documentación API | Springdoc OpenAPI (Swagger) | 2.3.0 |
| Pruebas | JUnit 5 + Mockito + MockMvc + JaCoCo | 114 pruebas, 85,6 % de líneas |

---

## 📦 Módulos del Sistema

| Módulo | Descripción |
|--------|-------------|
| 🔐 **Autenticación** | Login con JWT; permisos por rol aplicados en el servidor |
| 👤 **Usuarios** | Crear, editar, desactivar y reactivar cuentas (RF-015, RF-016) |
| 🧑‍⚕️ **Pacientes** | Registro, búsqueda y actualización |
| 📅 **Citas** | Agendamiento con validación de cruces y horario de atención, consulta de disponibilidad (HU-005), reprogramación, estados y anulación con auditoría |
| 🕒 **Horarios de atención** | Franjas por odontólogo; las citas solo se agendan dentro de ellas |
| 📋 **Historia Clínica** | Anamnesis cifrada y evoluciones cronológicas con diagnóstico y tratamiento (RF-012), que se anulan pero no se borran |
| 🦷 **Odontograma / Periodontograma** | Registro gráfico versionado del estado dental |
| 💰 **Planes de tratamiento** | Presupuesto, aceptación y registro de procedimientos realizados |
| 📎 **Documentos** | Adjuntos (PDF, JPG, PNG) guardados cifrados en GridFS |
| 📊 **Reportes** | Citas por estado e ingresos reales por procedimientos realizados en un rango de fechas |

### Roles del Sistema

| Rol | Permisos |
|-----|----------|
| `ADMINISTRADOR` | Todo, incluidos usuarios, horarios y reportes |
| `ODONTOLOGO` | Información clínica (historia, evoluciones, odontograma, planes, documentos), pacientes, consulta de agenda y cambio de estado de citas |
| `AUXILIAR` (alias `RECEPCIONISTA`) | Pacientes y agenda (agendar, reprogramar, anular). Sin acceso a información clínica |

Los permisos se aplican en `SecurityConfig` (no solo en el menú) y se verifican por HTTP en `ControlAccesoPorRolHttpTest`.

---

## 💻 Ejecución en Entorno Local (Sin Docker)

### Requisitos Previos
- **Java JDK 17** o superior
- **MongoDB Community Server 6.0** corriendo en `localhost:27017`
- **Node.js 18+** con npm (para el frontend)

### 1. Variables de entorno (obligatorias)

El backend no arranca sin estas variables. Los secretos no se guardan en el repositorio; el archivo [`.env.example`](./.env.example) sirve de plantilla.

| Variable | Obligatoria | Descripción |
|----------|-------------|-------------|
| `JWT_SECRET` | Sí | Secreto para firmar los tokens JWT. Mínimo 32 caracteres. |
| `ENCRYPTION_KEY` | Sí | Clave para cifrar con AES-256-GCM los campos sensibles de la historia clínica. Mínimo 32 caracteres. |
| `SPRING_DATA_MONGODB_URI` | No | Conexión a MongoDB. Por defecto `mongodb://localhost:27017/docquintero`. |
| `CORS_ALLOWED_ORIGINS` | No | Orígenes del frontend autorizados, separados por coma. Por defecto `http://localhost:4200,https://doc-quintero-frontend.onrender.com`. |
| `APP_ZONA_HORARIA` | No | Zona horaria del consultorio para "ahora" y "hoy" (citas en el pasado, reportes del día). Por defecto `America/Bogota`. Necesaria porque Render corre en UTC. |
| `LEGACY_ENCRYPTION_KEY` | No | Solo si la base tiene historias cifradas con la versión anterior (prefijo `ENC:`). Al guardarse de nuevo quedan cifradas con GCM. |

Generar un secreto: `openssl rand -base64 48`

```powershell
# PowerShell (Windows)
$env:JWT_SECRET="pegar-aqui-el-secreto-generado"
$env:ENCRYPTION_KEY="pegar-aqui-otra-clave-generada"
```
```bash
# Linux / macOS
export JWT_SECRET="pegar-aqui-el-secreto-generado"
export ENCRYPTION_KEY="pegar-aqui-otra-clave-generada"
```

En Render se configuran en **Environment** del servicio `doc-quintero-backend` (ya están declaradas en `render.yaml`).

### 2. Backend (Spring Boot)
```powershell
# Desde la raíz del proyecto, en la misma terminal donde se definieron las variables
.\mvnw.cmd spring-boot:run
```
La API quedará disponible en `http://localhost:8080`  
Swagger UI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

### 3. Inicializar Base de Datos (Primera vez)
```bash
mongosh mongodb://localhost:27017/docquintero database/init-mongo.js
```
Crea el administrador inicial `admin@docquintero.com` con contraseña `Admin123!` en la colección `users`. Cambie esa contraseña después del primer ingreso. Solo un administrador puede registrar nuevas cuentas.

### 4. Frontend (Angular)
```bash
cd doc-quintero-frontend
npm install
npm start
```
Aplicación disponible en: [http://localhost:4200](http://localhost:4200)

`npm start` usa `src/environments/environment.development.ts`, que apunta al backend local (`http://localhost:8080/api`). `npm run build` usa `src/environments/environment.ts`, que apunta a Render. Ver el [manual de instalación](docs-tecnica/manual-instalacion.md).

---

## ☁️ Despliegue en la Nube (Gratuito)

El proyecto está configurado para desplegarse automáticamente en Render. Consulta la guía completa en:

📘 [Manual de Instalación y Despliegue](docs-tecnica/manual-instalacion.md)

Los archivos de infraestructura ya incluidos en el repositorio son:
- [`Dockerfile`](./Dockerfile) — Para el despliegue del backend en Render
- [`render.yaml`](./render.yaml) — Configuración declarativa de Render

---

## 📚 Documentación del Proyecto

### Documentación Técnica

| Documento | Descripción |
|-----------|-------------|
| [Manual de Usuario](docs-tecnica/manual-usuario.md) | Guía de uso por rol: Admin, Odontólogo y Recepcionista |
| [Manual de Instalación y Despliegue](docs-tecnica/manual-instalacion.md) | Guía técnica de instalación local y en la nube (Render + MongoDB Atlas) |

### Gestión del Proyecto

| Documento | Descripción |
|-----------|-------------|
| [Requerimientos (RF y RNF)](gestion-proyecto/requerimientos/requerimientos.md) | Matriz completa de requerimientos funcionales y no funcionales |
| [Historias de Usuario](gestion-proyecto/historias-usuario/historias-usuario.md) | Historias de usuario con criterios de aceptación |
| [Diagramas de Diseño](gestion-proyecto/diagramas-diseño/diagramas-diseño.md) | Diagramas de clases, componentes y arquitectura |
| [Diagramas de Procesos](gestion-proyecto/diagramas-procesos/diagramas-procesos.md) | Flujos de procesos y casos de uso del sistema |

### Pruebas y Calidad

| Documento | Descripción |
|-----------|-------------|
| [Plan de Pruebas](pruebas/plan-pruebas.md) | Estrategia, alcance y tipos de prueba |
| [Reporte de Pruebas Unitarias](pruebas/reporte-unitarias.md) | Resultados de pruebas unitarias con JUnit 5 y JaCoCo |
| [Reporte de Rendimiento, Seguridad y Aceptación](pruebas/reporte-rendimiento-seguridad-aceptacion.md) | Resultados de pruebas de carga, seguridad y criterios de aceptación |


---

## 🧪 Pruebas

```powershell
# Requiere MongoDB en localhost:27017 (usa la base docquintero_test)
.\mvnw.cmd clean test
```

114 pruebas: unitarias con Mockito, de integración y de concurrencia contra MongoDB, y por HTTP con MockMvc (seguridad, roles, cuentas, documentos). La cobertura de líneas es del 85,6 %, medida también sobre `config` y `security`. El reporte se genera en `target/site/jacoco/index.html`; el detalle está en [pruebas/reporte-unitarias.md](pruebas/reporte-unitarias.md).

---

## 👨‍💻 Autores

Proyecto de Grado — Ingeniería de Sistemas  
**Consultorio Odontológico Doc Quintero**

| Nombre | 
|--------|
| Juan Camilo Espitia |
| Juan Diego Olarte |

