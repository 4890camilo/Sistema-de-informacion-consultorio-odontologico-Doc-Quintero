# Documentación de la API REST
## Sistema de Información - Consultorio Odontológico Doc Quintero

Generada a partir de la especificación OpenAPI del backend (`/api-docs`). La versión interactiva está en `/swagger-ui.html` del servidor; la especificación completa, con esquemas de solicitud y respuesta, está en [`openapi.json`](openapi.json).

**Autenticación:** todas las rutas, excepto `POST /api/auth/login`, exigen el encabezado `Authorization: Bearer <token JWT>` (RF-017, RNF-003). Sin token o con un token inválido responden **401**; con un rol sin permiso, **403**. Las peticiones con operadores de MongoDB (`$ne`, `$gt`...) responden **400** (filtro anti-inyección NoSQL).

### Autenticación

| Método | Ruta | Descripción | Roles |
|---|---|---|---|
| `POST` | `/api/auth/login` | Iniciar sesión | Público |
| `GET` | `/api/auth/me` | Obtener info del usuario actual | Autenticado |
| `POST` | `/api/auth/register` | Registrar nuevo usuario | Administrador |

### Citas

| Método | Ruta | Descripción | Roles |
|---|---|---|---|
| `GET` | `/api/citas` | Listar todas las citas | Todos los roles |
| `POST` | `/api/citas` | Crear cita | Administrador, Auxiliar |
| `GET` | `/api/citas/agenda-dia` | Agenda del día de un odontólogo (HU-005) | Todos los roles |
| `GET` | `/api/citas/disponibilidad` | Horas libres de un odontólogo en una fecha (HU-005) | Todos los roles |
| `GET` | `/api/citas/paciente/{pacienteId}` | Listar citas de un paciente | Todos los roles |
| `GET` | `/api/citas/rango` | Filtrar citas por rango de fechas | Todos los roles |
| `DELETE` | `/api/citas/{id}` | Cancelar cita | Administrador, Auxiliar |
| `GET` | `/api/citas/{id}` | Obtener cita por ID | Todos los roles |
| `PUT` | `/api/citas/{id}` | Actualizar cita | Administrador, Auxiliar |
| `PATCH` | `/api/citas/{id}/estado` | Cambiar estado de la cita | Todos los roles |
| `PUT` | `/api/citas/{id}/reschedule` | Reprogramar fecha y hora de la cita | Administrador, Auxiliar |

### Documentos

| Método | Ruta | Descripción | Roles |
|---|---|---|---|
| `POST` | `/api/documentos` | Subir un documento (PDF, JPG o PNG, máximo 10 MB) | Administrador, Odontólogo |
| `GET` | `/api/documentos/paciente/{pid}` | Listar los documentos vigentes de un paciente | Administrador, Odontólogo |
| `PATCH` | `/api/documentos/{id}/anular` | Anular un documento indicando el motivo (no se borra) | Administrador, Odontólogo |
| `GET` | `/api/documentos/{id}/download` | Descargar un documento | Administrador, Odontólogo |

### Evoluciones

| Método | Ruta | Descripción | Roles |
|---|---|---|---|
| `GET` | `/api/historia-clinica/{hcId}/evoluciones` | Listar evoluciones de la historia clínica (más reciente primero) | Administrador, Odontólogo |
| `POST` | `/api/historia-clinica/{hcId}/evoluciones` | Registrar una nueva evolución | Administrador, Odontólogo |
| `PATCH` | `/api/historia-clinica/{hcId}/evoluciones/{id}/anular` | Anular una evolución indicando el motivo (no se borra) | Administrador, Odontólogo |

### Historia Clínica

| Método | Ruta | Descripción | Roles |
|---|---|---|---|
| `POST` | `/api/historia-clinica` | Crear historia clínica | Administrador, Odontólogo |
| `GET` | `/api/historia-clinica/paciente/{pid}` | Obtener historia clínica por paciente | Administrador, Odontólogo |
| `PUT` | `/api/historia-clinica/{id}` | Actualizar historia clínica | Administrador, Odontólogo |

### Horarios de atención

| Método | Ruta | Descripción | Roles |
|---|---|---|---|
| `GET` | `/api/horarios/{odontologoId}` | Horario de un odontólogo (o el horario por defecto si no tiene uno) | Todos los roles |
| `PUT` | `/api/horarios/{odontologoId}` | Guardar el horario de un odontólogo | Administrador |

### Odontograma

| Método | Ruta | Descripción | Roles |
|---|---|---|---|
| `PATCH` | `/api/historia-clinica/odontograma/{id}/anular` | Anular versión de odontograma | Administrador, Odontólogo |
| `GET` | `/api/historia-clinica/{hcId}/odontograma` | Historial de versiones de odontograma | Administrador, Odontólogo |
| `POST` | `/api/historia-clinica/{hcId}/odontograma` | Crear nueva versión de odontograma | Administrador, Odontólogo |
| `GET` | `/api/historia-clinica/{hcId}/odontograma/actual` | Obtener odontograma actual activo | Administrador, Odontólogo |

### Odontólogos

| Método | Ruta | Descripción | Roles |
|---|---|---|---|
| `GET` | `/api/odontologos` | Listar odontólogos activos | Autenticado |

### Pacientes

| Método | Ruta | Descripción | Roles |
|---|---|---|---|
| `GET` | `/api/pacientes` | Listar pacientes | Todos los roles |
| `POST` | `/api/pacientes` | Crear paciente | Todos los roles |
| `GET` | `/api/pacientes/cedula/{num}` | Buscar paciente por cédula | Todos los roles |
| `DELETE` | `/api/pacientes/{id}` | Desactivar paciente | Administrador |
| `GET` | `/api/pacientes/{id}` | Obtener paciente por ID | Todos los roles |
| `PUT` | `/api/pacientes/{id}` | Actualizar paciente | Todos los roles |

### Periodontograma

| Método | Ruta | Descripción | Roles |
|---|---|---|---|
| `GET` | `/api/historia-clinica/{hcId}/periodontograma` | Obtener todos los controles periodontales | Administrador, Odontólogo |
| `POST` | `/api/historia-clinica/{hcId}/periodontograma` | Crear nuevo control periodontal | Administrador, Odontólogo |
| `GET` | `/api/historia-clinica/{hcId}/periodontograma/actual` | Obtener control periodontal más reciente | Administrador, Odontólogo |
| `PATCH` | `/api/historia-clinica/{hcId}/periodontograma/{pid}/anular` | Anular control periodontal | Administrador, Odontólogo |

### Planes de tratamiento

| Método | Ruta | Descripción | Roles |
|---|---|---|---|
| `POST` | `/api/planes-tratamiento` | Crear un plan (los totales los calcula el servidor) | Administrador, Odontólogo |
| `GET` | `/api/planes-tratamiento/paciente/{pacienteId}` | Planes de un paciente, del más reciente al más antiguo | Administrador, Odontólogo |
| `GET` | `/api/planes-tratamiento/{id}` | Obtener un plan | Administrador, Odontólogo |
| `PATCH` | `/api/planes-tratamiento/{id}/estado` | Cambiar el estado: ACEPTADO, FINALIZADO o CANCELADO | Administrador, Odontólogo |
| `PATCH` | `/api/planes-tratamiento/{id}/prestaciones/{indice}/realizar` | Registrar un procedimiento del plan como realizado | Administrador, Odontólogo |

### Reportes

| Método | Ruta | Descripción | Roles |
|---|---|---|---|
| `GET` | `/api/reportes/resumen` | Resumen de indicadores | Administrador, Odontólogo |

### Usuarios

| Método | Ruta | Descripción | Roles |
|---|---|---|---|
| `GET` | `/api/usuarios` | Listar cuentas | Administrador |
| `GET` | `/api/usuarios/{id}` | Obtener una cuenta | Administrador |
| `PUT` | `/api/usuarios/{id}` | Editar nombre, correo, roles y, opcionalmente, la contraseña | Administrador |
| `PATCH` | `/api/usuarios/{id}/activar` | Reactivar una cuenta | Administrador |
| `PATCH` | `/api/usuarios/{id}/desactivar` | Desactivar una cuenta: no puede iniciar sesión y su token deja de servir | Administrador |

### documento-clinico-controller

| Método | Ruta | Descripción | Roles |
|---|---|---|---|
| `POST` | `/api/documentos-clinicos/generar-receta` |  | Administrador, Odontólogo |
| `GET` | `/api/documentos-clinicos/paciente/{pacienteId}` |  | Administrador, Odontólogo |
