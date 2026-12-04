# Diagramas de Arquitectura y Diseño
## Consultorio Odontológico Doc Quintero

Diagramas de los Anexos 5 a 10 del documento de grado, con su correspondencia en el código del repositorio.

---

### 1. Arquitectura en capas (Anexo 5)

![Diagrama de arquitectura](anexo05-diagrama-arquitectura.png)

| Capa | Código |
|---|---|
| Presentación (Angular 21): módulos Auth, Pacientes, Citas, Historia clínica y Reportes | `producto/frontend/src/app/{auth,pacientes,citas,historiaclinica,reportes}` |
| Lógica de negocio (Spring Boot): Controller, Service, Repository, Models, Security y Config | `producto/backend/src/main/java/com/docquintero/consultorio/<módulo>/{controller,service,repo,model}`, `security/` y `config/` |
| Datos (MongoDB) | Colecciones del Anexo 8 (sección 4) |

### 2. Componentes (Anexo 6)

![Diagrama de componentes](anexo06-diagrama-componentes.png)

| Componente | Implementación |
|---|---|
| Auth module: guard de rutas e interceptor JWT | `auth/auth.guard.ts`, `auth/role.guard.ts`, `auth/jwt-interceptor.ts` |
| Usuarios: gestión de cuentas | `auth/usuarios/` (frontend), `UsuarioController` y `UsuarioService` (backend) |
| Security config: filtro JWT, CSFLE y BCrypt | `config/SecurityConfig.java`, `security/AuthTokenFilter.java`, `config/CsfleConfig.java`, `BCryptPasswordEncoder` (factor 10) |
| Config: CORS, propiedades y beans | `config/SecurityConfig.java` (CORS), `application.properties`, `config/MongoConfig.java` |

### 3. Contexto (Anexo 7)

![Diagrama de contexto](anexo07-diagrama-contexto.png)

### 4. Modelo de documentos MongoDB (Anexo 8)

![Modelo de documentos](anexo08-modelo-documentos.png)

Cada colección del diagrama corresponde a una clase de dominio. Los campos se guardan con los nombres del diagrama (`@Field`) y los marcados con candado se cifran con MongoDB CSFLE (`@ExplicitEncrypted`): **(det.)** determinístico y **(aleat.)** aleatorio.

| Colección / embebido | Clase | Campos cifrados con CSFLE |
|---|---|---|
| `users` | `auth.model.Usuario` | — (`password_hash` con BCrypt) |
| ↳ `Professional`, `WorkingHour` | `Usuario.Professional`, `Usuario.WorkingHour` | — |
| `patients` | `pacientes.model.Paciente` | `document_number` (det.), `medical` (aleat.), `guardian` (aleat.), `demographics.address` y `contact.phone` (aleat.) |
| ↳ `Demographics`, `Contact`, `Medical`, `Guardian`, `ContactLog` | `Paciente.Demographics`, `.Contact`, `.Medical`, `.Guardian`, `.ContactLog` | |
| `appointments` | `citas.model.Cita` | — |
| ↳ `Cancellation` | `Cita.Cancellation` | |
| `clinical_records` | `historiaclinica.model.HistoriaClinica` | `chief_complaint`, `background`, `current_odontogram` (aleat.) |
| ↳ `MedicalBackground` | `historiaclinica.model.Anamnesis` (`personal`, `family`, `surgical`, `habits`) | |
| ↳ `Odontogram`, `Tooth`, `Surface`, `PlanItem` | `HistoriaClinica.OdontogramaActual`, `.Tooth`, `.Surface`, `.PlanItem` | |
| `clinical_evolutions` | `historiaclinica.model.Evolucion` | `diagnoses`, `treatment`, `observations`, `session_odontogram` (aleat.) |
| ↳ `Diagnosis`, `SessionOdontogram` | `Evolucion.Diagnosis`, `Evolucion.SessionOdontogram` | |

Colecciones de apoyo de los componentes del Anexo 17 (no aparecen en el Anexo 8 porque guardan historial o archivos):

| Colección | Clase | Uso |
|---|---|---|
| `odontogram_versions` | `Odontograma` | Historial de versiones del odontograma (la vigente se copia en `clinical_records.current_odontogram`) |
| `periodontograms` | `Periodontograma` | Controles periodontales |
| `treatment_plans` | `PlanTratamiento` | Planes con valores (su resumen se copia en `clinical_records.treatment_plan`) |
| `documents`, `fs.files`, `fs.chunks` | `Documento` + GridFS | Archivos adjuntos cifrados con CSFLE |
| `clinical_documents` | `DocumentoClinico` | Recetas, consentimientos y presupuestos generados |
| `__keyVault` | — | Clave de datos de CSFLE |
| `agenda_bloqueos` | — | Bloqueo por odontólogo y día para evitar citas simultáneas |

### 5. Contenedores C4, nivel 2 (Anexo 9)

![Diagrama de contenedores](anexo09-diagrama-contenedores.png)

| Contenedor | Implementación |
|---|---|
| Single-Page Application (Angular 21, TypeScript) | `producto/frontend` |
| API Backend (Spring Boot 3.2, Java 17): auth/security, pacientes, citas, historia clínica, documentos y reportes | `producto/backend` |
| Base de datos (MongoDB), con campos clínicos cifrados con CSFLE | `producto/database`, `config/CsfleConfig.java` |

### 6. Despliegue (Anexo 10)

![Diagrama de despliegue](anexo10-diagrama-despliegue.png)

| Elemento del diagrama | Implementación |
|---|---|
| Frontend Angular: SPA compilada servida por Nginx en el puerto 80 | Servicio `frontend` de `docker-compose.yml` (`producto/frontend/Dockerfile` y `nginx.conf`) |
| Backend Spring Boot 3, Java 17, JAR ejecutable en el puerto 8080 | Servicio `backend` (`Dockerfile` de la raíz) |
| Spring Security: filtro JWT, CSFLE, BCrypt ≥ 10 y anti-inyección NoSQL en todos los endpoints | `SecurityConfig`, `AuthTokenFilter`, `CsfleConfig`, `AntiInyeccionNoSqlFilter` |
| MongoDB en el puerto 27017, accesible solo desde el backend | Servicio `mongo` sin puerto publicado, en la red interna de Docker |
| Disco externo de respaldo periódico | `scripts/respaldo-mongo.ps1` (programable cada semana) y `scripts/restaurar-mongo.ps1` |
| Servidor local en LAN, sin salida a Internet | Despliegue on-premise; ver `producto/docs-tecnica/manual-instalacion.md`, sección 3 |
