# REPORTE DE PRUEBAS DE SEGURIDAD (RNF-003, RNF-004)
## Proyecto de Grado: Sistema de Información para el Consultorio Odontológico Doc Quintero

> Parte del informe de pruebas del Anexo 16. Las demás partes están en `pruebas/rendimiento/`, `pruebas/seguridad/` y `pruebas/aceptacion/`.

## 4. CONTROLES DE SEGURIDAD

Estado de los controles en el código actual. Cada uno tiene pruebas automatizadas que lo verifican (columna *Prueba*).

| Control | Implementación | Prueba | Estado |
|---|---|---|:-:|
| Autenticación | Spring Security + JWT sin estado. El secreto se lee de `JWT_SECRET` (mínimo 32 caracteres) y no está en el repositorio. Las peticiones sin token responden 401. | `GestionCuentasHttpIntegrationTest` | Implementado |
| Contraseñas | `BCryptPasswordEncoder` (10 rondas, con sal). | `AuthServiceTest` | Implementado |
| Cuentas desactivadas | No pueden iniciar sesión y reciben la misma respuesta que unas credenciales incorrectas (401, sin revelar el estado de la cuenta, HU-001). Su token deja de servir de inmediato. | `GestionCuentasHttpIntegrationTest` | Implementado |
| Registro de cuentas | Solo un administrador autenticado puede crear cuentas; el rol es obligatorio. | `ControlAccesoPorRolHttpTest` | Implementado |
| Control de acceso por rol | Matriz aplicada en `SecurityConfig` (ver `config/Roles.java`): la información clínica y los reportes solo son accesibles para odontólogo y administrador; las cuentas, solo para el administrador. Cada cuenta tiene un único rol (HU-014). | `ControlAccesoPorRolHttpTest` (por HTTP, con los tres roles) | Implementado |
| Cifrado de datos sensibles (RNF-003) | **MongoDB CSFLE** en modo explícito (libmongocrypt, `mongodb-crypt`). Algoritmo AEAD_AES_256_CBC_HMAC_SHA_512: **determinístico** para `patients.document_number` (permite la búsqueda por igualdad y el índice único) y **aleatorio** para `medical`, `guardian`, dirección y teléfonos del paciente, `chief_complaint`, `background` y `current_odontogram` de la historia, y `diagnoses`, `treatment`, `observations` y `session_odontogram` de las evoluciones. También cifra los archivos adjuntos (GridFS), las versiones de odontograma y los periodontogramas. La clave de datos está en `__keyVault`, protegida por una clave maestra de 96 bytes derivada de `ENCRYPTION_KEY`. En la base solo hay BinData subtipo 6. | `CsfleIntegrationTest`, `MigracionModeloDatosIntegrationTest`, `DocumentosHttpIntegrationTest` | Implementado |
| Inyección NoSQL (Anexo 10) | Filtro `AntiInyeccionNoSqlFilter` en la cadena de Spring Security, antes de la autenticación, para **todos los endpoints**: rechaza con 400 las claves que empiezan por `$` en el cuerpo JSON y los operadores en los parámetros (`campo[$ne]=`, `?q={"$gt":""}`). Además, las consultas usan repositorios tipados y el texto de búsqueda se escapa antes de usarse como expresión regular (evita ReDoS). | `AntiInyeccionNoSqlHttpTest`, `PacienteServiceTest` | Implementado |
| Inyección de HTML (XSS) en documentos generados | Las plantillas de receta, consentimiento y presupuesto escapan el texto del usuario. | `TemplateServiceTest` | Implementado |
| CORS | Solo los orígenes de `CORS_ALLOWED_ORIGINS`. | — | Implementado |
| Archivos adjuntos | Solo PDF, JPG o PNG, de máximo 10 MB. El nombre del archivo se limpia de rutas. | `DocumentosHttpIntegrationTest` | Implementado |
| Sesión (HU-002) | Cierre voluntario; cierre automático tras 30 minutos de inactividad en el frontend; token con expiración máxima de 24 h. | — (verificación manual) | Implementado |
| Auditoría | Usuario y fecha en anamnesis, evoluciones, anulaciones, documentos, planes y cada cambio de estado de las citas. | `EvolucionServiceTest`, `CitaServiceTest` | Implementado |

---

