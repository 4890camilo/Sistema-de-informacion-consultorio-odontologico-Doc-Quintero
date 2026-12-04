# Sistema de Información - Consultorio Odontológico Doc Quintero

Sistema de información para la gestión administrativa y clínica del **Consultorio Odontológico Doc Quintero** (Proyecto de Grado, Ingeniería de Sistemas, Universidad El Bosque). Digitaliza el agendamiento de citas, las historias clínicas, la gestión de pacientes y los reportes del consultorio.

---

## Documentación

| Documento | En línea | PDF |
|---|---|---|
| **Manual de usuario** (por rol, con capturas de cada pantalla) | [manual-usuario.md](producto/docs-tecnica/manual-usuario.md) | [Manual_de_Usuario_Doc_Quintero.pdf](producto/docs-tecnica/pdf/Manual_de_Usuario_Doc_Quintero.pdf) |
| **Manual de instalación y despliegue** (local, on-premise con Docker y Render) | [manual-instalacion.md](producto/docs-tecnica/manual-instalacion.md) | [Manual_de_Instalacion_y_Despliegue_Doc_Quintero.pdf](producto/docs-tecnica/pdf/Manual_de_Instalacion_y_Despliegue_Doc_Quintero.pdf) |
| **Documentación de la API REST** (rutas y roles) | [api-rest.md](producto/docs-tecnica/api/api-rest.md) | [Documentacion_API_REST_Doc_Quintero.pdf](producto/docs-tecnica/pdf/Documentacion_API_REST_Doc_Quintero.pdf) |
| Historias de usuario (Anexo 1) | [historias-usuario.md](gestion-proyecto/historias-usuario/historias-usuario.md) | |
| Matriz de requerimientos (Anexo 2) | [requerimientos.md](gestion-proyecto/requerimientos/requerimientos.md) | |
| Diagramas de diseño (Anexos 5 a 10) | [diagramas-diseño.md](gestion-proyecto/diagramas-diseño/diagramas-diseño.md) | |
| Reporte de pruebas unitarias y cobertura | [reporte-unitarias.md](pruebas/unitarias/reporte-unitarias.md) | |

---

## Estructura del repositorio (Tabla 2 del documento de grado)

| Fase | Entregable | Carpeta |
|------|-----------|---------|
| Producto final | Sistema de información web | [`/producto/`](producto/) |
| Análisis | Historias de usuario HU-001 a HU-014 | [`/gestion-proyecto/historias-usuario/`](gestion-proyecto/historias-usuario/historias-usuario.md) |
| Análisis | Requerimientos RF-001 a RF-018 y RNF-001 a RNF-005 | [`/gestion-proyecto/requerimientos/`](gestion-proyecto/requerimientos/requerimientos.md) |
| Análisis | Diagramas de proceso TO-BE (BPMN 2.0) | [`/gestion-proyecto/diagramas-procesos/`](gestion-proyecto/diagramas-procesos/diagramas-procesos.md) |
| Diseño | Arquitectura, componentes, contexto, modelo de documentos y despliegue (Anexos 5 a 10) | [`/gestion-proyecto/diagramas-diseño/`](gestion-proyecto/diagramas-diseño/diagramas-diseño.md) |
| Diseño | Diagrama de contenedores C4 (Anexo 9) | [`/management-project/design-diagrams/`](management-project/design-diagrams/README.md) |
| Construcción | Frontend Angular (módulos `/auth`, `/pacientes`, `/citas`, `/historiaclinica`, `/reportes`) | [`/producto/frontend/`](producto/frontend/) |
| Construcción | Backend Spring Boot en capas (controller, service, repo, model, config, security) | [`/producto/backend/`](producto/backend/) |
| Construcción | Scripts de base de datos MongoDB (índices, colecciones, administrador inicial) | [`/producto/database/`](producto/database/README.md) |
| Construcción | Documentación técnica (Anexo 17) | [`/producto/docs-tecnica/`](producto/docs-tecnica/manual-instalacion.md) |
| Pruebas | Plan de pruebas y trazabilidad HU ↔ casos de prueba | [`/pruebas/plan-pruebas/`](pruebas/plan-pruebas/plan-pruebas.md) |
| Pruebas | Pruebas unitarias y cobertura (JaCoCo) | [`/pruebas/unitarias/`](pruebas/unitarias/reporte-unitarias.md) |
| Pruebas | Pruebas de rendimiento (JMeter) | [`/pruebas/rendimiento/`](pruebas/rendimiento/reporte-rendimiento.md) |
| Pruebas | Pruebas de seguridad | [`/pruebas/seguridad/`](pruebas/seguridad/reporte-seguridad.md) |
| Pruebas | Aceptación y eficacia operativa (cronometraje, citas duplicadas) | [`/pruebas/aceptacion/`](pruebas/aceptacion/reporte-aceptacion.md) |

En la raíz quedan los archivos de construcción y despliegue: `pom.xml` (agregador de Maven), `mvnw`, `Dockerfile`, `docker-compose.yml`, `render.yaml`, `.env.example` y `scripts/` (respaldos).

---

## Arquitectura

Arquitectura en tres capas (Anexo 5): Angular 21 (presentación), Spring Boot 3.2 con Java 17 (lógica de negocio) y MongoDB (datos).

- **Seguridad:** Spring Security con filtro JWT, filtro anti-inyección NoSQL en todos los endpoints, BCrypt con factor de costo 10 y control de acceso por rol aplicado en el servidor.
- **Cifrado:** MongoDB **CSFLE** (Client-Side Field Level Encryption) en modo explícito con libmongocrypt. El número de documento del paciente usa cifrado determinístico, para poder buscarlo. Los datos clínicos y de contacto usan cifrado aleatorio.
- **Modelo de documentos (Anexo 8):** colecciones `users` (con `professional.working_hours`), `patients`, `appointments`, `clinical_records` y `clinical_evolutions`.

### Despliegue

| Entorno | Para qué | Cómo |
|---------|----------|------|
| **Local on-premise** (Anexo 10) | Operación del consultorio | `docker compose up -d --build`: Nginx sirve el frontend en el puerto 80, el backend usa el 8080 y MongoDB solo es accesible desde el backend. Respaldos al disco externo con `scripts/respaldo-mongo.ps1`. |
| **Render** | Evaluación por el director y el jurado | Backend: [doc-quintero-backend.onrender.com](https://doc-quintero-backend.onrender.com/swagger-ui.html). Frontend: [doc-quintero-frontend.onrender.com](https://doc-quintero-frontend.onrender.com). |

> El plan gratuito de Render se suspende por inactividad: la primera petición puede tardar entre 30 y 60 segundos.

Las credenciales de revisión no se publican en el repositorio; se entregan por correo institucional al jurado y al director.

---

## Módulos

| Módulo | Historias | Descripción |
|--------|-----------|-------------|
| Autenticación | HU-001, HU-002 | Inicio de sesión con JWT. Mensaje genérico ante credenciales inválidas o cuenta inactiva. Cierre de sesión voluntario y por 30 minutos de inactividad. |
| Pacientes | HU-003, HU-004 | Registro con identificación única. Búsqueda por número exacto o por nombre, ordenada por nombre. |
| Citas | HU-005 a HU-008 | Agenda del día con intervalos libres y ocupados, agendamiento sin cruces dentro del horario configurado, reprogramación, cancelación que conserva el registro, y citas de cada paciente. |
| Historia clínica | HU-009 a HU-011 | Una historia por paciente con fecha y profesional responsable. Evoluciones cronológicas con diagnóstico (CIE-10), tratamiento y observaciones. Odontograma y periodontograma versionados. |
| Reportes | HU-012 | Citas por estado y porcentaje de ocupación según los horarios configurados. Lo consultan el administrador y el odontólogo. |
| Cuentas | HU-013, HU-014 | Crear y editar cuentas, asignar uno de los tres roles, y desactivar o reactivar cuentas. |

| Rol | Permisos |
|-----|----------|
| `ADMINISTRADOR` | Todo, incluidos cuentas, horarios y reportes |
| `ODONTOLOGO` | Información clínica, reportes, pacientes, consulta de agenda y cambio de estado de citas |
| `AUXILIAR` | Pacientes y agenda (agendar, reprogramar, anular). Sin acceso a información clínica |

---

## Ejecución local (desarrollo)

Requisitos: JDK 17, MongoDB 6+ en `localhost:27017` y Node.js 20.

```powershell
# 1. Variables obligatorias (ver .env.example)
$env:JWT_SECRET="pegar-un-secreto-de-al-menos-32-caracteres"
$env:ENCRYPTION_KEY="pegar-otra-clave-de-al-menos-32-caracteres"

# 2. Backend (desde la raíz del repositorio)
.\mvnw.cmd -pl producto/backend spring-boot:run

# 3. Frontend
cd producto/frontend; npm install; npm start
```

La aplicación queda en http://localhost:4200 y la API en http://localhost:8080 (Swagger en `/swagger-ui.html`). Al arrancar, el backend crea los índices, la clave de datos de CSFLE y el administrador inicial si se ejecutó [`producto/database/init-mongo.js`](producto/database/README.md).

`ENCRYPTION_KEY` se usa para derivar la clave maestra de CSFLE. **Si se pierde, los datos cifrados no se pueden recuperar**: guárdela fuera del servidor.

Guía completa: [manual de instalación](producto/docs-tecnica/manual-instalacion.md). Uso por rol, con capturas: [manual de usuario](producto/docs-tecnica/manual-usuario.md). API: [documentación REST](producto/docs-tecnica/api/api-rest.md). Versiones en PDF en [`producto/docs-tecnica/pdf/`](producto/docs-tecnica/pdf/).

Datos ficticios de demostración: `python scripts/datos-demo.py http://localhost:8080/api` (ver las variables al inicio del script).

---

## Pruebas

```powershell
# Requiere MongoDB en localhost:27017 (usa la base docquintero_test)
.\mvnw.cmd clean verify
.\mvnw.cmd surefire-report:report-only -pl producto/backend
```

El reporte de cobertura queda en `producto/backend/target/site/jacoco/index.html`. El detalle por clase y la trazabilidad con las historias de usuario están en [`pruebas/unitarias/`](pruebas/unitarias/reporte-unitarias.md) y [`pruebas/plan-pruebas/`](pruebas/plan-pruebas/plan-pruebas.md).

---

## Autores

Proyecto de Grado — Ingeniería de Sistemas, Universidad El Bosque

| Nombre |
|--------|
| Juan Camilo Espitia Sandoval |
| Juan Diego Olarte Ramírez |

---

## Historial del repositorio y sprints

El trabajo se presenta organizado por los **sprints del documento de grado**: un pull request por sprint (Sprint 1 a Sprint 10), con las historias de usuario que se planearon para cada uno, más el **Sprint 11** con las correcciones de la evaluación del jurado. Cada pull request se puede revisar por separado en la pestaña *Pull requests → Closed*.

| Sprint | Objetivo | Historias |
|---|---|---|
| 1 | Autenticación y acceso seguro | HU-001, HU-002 |
| 2 | Gestión de pacientes | HU-003, HU-004 |
| 3 | Disponibilidad y programación de citas | HU-005, HU-006 |
| 4 | Gestión y consulta de citas | HU-007, HU-008 |
| 5 | Historia clínica electrónica: creación | HU-009 |
| 6 | Consulta y evolución clínica | HU-010, HU-011 |
| 7 | Gestión de cuentas | HU-013, HU-014 |
| 8 | Reportes y consolidación operativa | HU-012 |
| 9 | Integración, seguridad y estabilización | HU-001, HU-006 |
| 10 | Validación integral y preparación para aceptación | HU-010, HU-012 |
| 11 | Correcciones de la evaluación del jurado | Todas |

**Transparencia:** esta organización por pull requests se hizo en diciembre de 2026, después de la evaluación del jurado, y las fechas de los commits son las de esa reorganización. El historial original de commits, con sus fechas reales, se conserva sin cambios en la rama [`historial-original`](../../tree/historial-original).
