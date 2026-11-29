# Informe de Pruebas Automatizadas y Cobertura
## Proyecto de Grado: Sistema de Información para el Consultorio Odontológico Doc Quintero

**Programa:** Ingeniería de Sistemas
**Autores:** Juan Camilo Espitia, Juan Diego Olarte
**Fecha de ejecución:** 28 de noviembre de 2026
**Entorno:** Java 17, Spring Boot 3.2.0, JUnit 5.10.1, Mockito 5.7.0, JaCoCo 0.8.11, MongoDB local

> **Revisión de noviembre de 2026.** Este informe reemplaza la versión de octubre de 2026, que reportaba 26 pruebas. Todos los números de este documento salen de `./mvnw test`, de los reportes de Surefire (`target/surefire-reports/`) y del reporte de JaCoCo (`target/site/jacoco/jacoco.csv`). Para reproducirlos, ejecute el comando de la sección 5.

---

## 1. Resumen

| Indicador | Resultado |
|---|---|
| Pruebas ejecutadas | **111** |
| Fallidas / con error / omitidas | 0 / 0 / 0 |
| Clases de prueba | 19 |
| Cobertura de líneas (JaCoCo) | **85,3 %** (937 de 1.099 líneas) |
| Cobertura de ramas (JaCoCo) | **62,9 %** (283 de 450 ramas) |
| Paquetes excluidos de la cobertura | Solo `model`, `dto` y la clase `Application`: clases de datos generadas con Lombok, sin lógica. **`config` y `security` sí se miden.** |

---

## 2. Tipos de prueba

| Tipo | Qué verifica | Clases |
|---|---|---|
| **Unitarias (Mockito)** | La lógica de cada servicio aislada de la base de datos. | `AuthServiceTest`, `UsuarioServiceTest`, `CitaServiceTest`, `HorarioServiceTest`, `EvolucionServiceTest`, `HistoriaClinicaServiceTest`, `OdontogramaServiceTest`, `PeriodontogramaServiceTest`, `PlanTratamientoServiceTest`, `PacienteServiceTest`, `ReporteServiceTest`, `TemplateServiceTest` |
| **Unitarias de seguridad** | Cifrado AES-256-GCM (incluida la detección de datos alterados) y cifrado automático de campos al guardar. | `EncryptionServiceTest`, `MongoCsfleEventListenerTest` |
| **Integración por HTTP (MockMvc + MongoDB)** | La cadena completa: filtro JWT, reglas de `SecurityConfig`, controladores, manejo de errores y base de datos real. | `GestionCuentasHttpIntegrationTest`, `ControlAccesoPorRolHttpTest`, `DocumentosHttpIntegrationTest` |
| **Integración de servicio (MongoDB)** | Reglas de agenda contra la base real, sin HTTP. Los intentos son secuenciales; **no es una prueba de concurrencia**. | `CitaDuplicidadIntegrationTest` |
| **Arranque** | Que el contexto de Spring inicia con la configuración de pruebas. **No verifica ninguna historia de usuario.** | `DocQuinteroBackendApplicationTests` |

---

## 3. Detalle por clase

| Clase de prueba | Pruebas | Qué cubre |
|---|:-:|---|
| `auth.GestionCuentasHttpIntegrationTest` | 6 | 401 sin token; 403 para un odontólogo en `/api/usuarios`; edición de cuenta por el administrador; una cuenta desactivada pierde el token y el login (403); contraseña incorrecta responde 401; el administrador no puede desactivarse a sí mismo. |
| `auth.service.AuthServiceTest` | 5 | Login, registro y correo duplicado. |
| `auth.service.UsuarioServiceTest` | 9 | Editar cuenta (con y sin contraseña); correo duplicado; desactivar sin borrar; reactivar; no desactivarse a sí mismo; no dejar el sistema sin administradores; 404. |
| `citas.CitaDuplicidadIntegrationTest` | 1 | 5 intentos de cruce de horario rechazados contra MongoDB. |
| `citas.service.CitaServiceTest` | 19 | Crear, editar, reprogramar, cambiar estado y anular; cruces al crear, editar y reprogramar; fecha pasada; paciente inexistente; fuera de horario; cita anulada; disponibilidad. |
| `citas.service.HorarioServiceTest` | 4 | Horario por defecto, horario guardado, franjas inválidas o cruzadas. |
| `config.ControlAccesoPorRolHttpTest` | 3 | Matriz de permisos por HTTP para administrador, odontólogo y auxiliar (33 combinaciones de ruta y rol). |
| `documentos.DocumentosHttpIntegrationTest` | 2 | Subir, descargar y anular. El archivo queda cifrado en GridFS y se recupera íntegro. Se rechazan tipos no permitidos. |
| `documentos.TemplateServiceTest` | 2 | Escape de HTML en recetas, consentimientos y presupuestos (XSS). |
| `historiaclinica.service.EvolucionServiceTest` | 8 | Cada evolución es un registro nuevo; diagnóstico, tratamiento y profesional; fecha futura; anular con motivo sin borrar; no anular dos veces ni una de otra historia. |
| `historiaclinica.service.HistoriaClinicaServiceTest` | 4 | Consultar por paciente (existente e inexistente), crear y rechazar una historia duplicada. |
| `historiaclinica.service.OdontogramaServiceTest` | 7 | Versiones, versión activa y anulación. |
| `historiaclinica.service.PeriodontogramaServiceTest` | 8 | Controles, cálculo de inserción y anulación validando la historia clínica. |
| `historiaclinica.service.PlanTratamientoServiceTest` | 8 | Totales calculados en el servidor; descuento; procedimiento realizado con valor cobrado; finalización automática; transiciones de estado. |
| `pacientes.service.PacienteServiceTest` | 11 | CRUD, validaciones y escape de la búsqueda. |
| `reportes.service.ReporteServiceTest` | 3 | Citas atendidas (solo `ATENDIDA`) e ingresos reales por procedimientos realizados en el rango. |
| `security.EncryptionServiceTest` | 8 | Cifrado y descifrado GCM de textos y archivos; IV distinto en cada cifrado; falla si el dato fue alterado; claves ausentes o cortas; lectura del formato anterior. |
| `security.MongoCsfleEventListenerTest` | 2 | Los campos `@EncryptedField` de una evolución se guardan cifrados y se leen descifrados. |
| `DocQuinteroBackendApplicationTests` | 1 | Arranque del contexto. |
| **Total** | **111** | |

---

## 4. Cobertura por paquete

| Paquete | Líneas cubiertas | % líneas | Ramas cubiertas | % ramas |
|---|:-:|:-:|:-:|:-:|
| `auth.controller` | 9 / 19 | 47,4 % | — | — |
| `auth.service` | 69 / 75 | 92,0 % | 26 / 40 | 65,0 % |
| `citas.controller` | 3 / 24 | 12,5 % | 0 / 14 | 0,0 % |
| `citas.service` | 188 / 202 | 93,1 % | 85 / 142 | 59,9 % |
| `config` | 82 / 88 | 93,2 % | 2 / 4 | 50,0 % |
| `documentos.controller` | 13 / 31 | 41,9 % | 0 / 6 | 0,0 % |
| `documentos.service` | 69 / 80 | 86,2 % | 20 / 38 | 52,6 % |
| `historiaclinica.controller` | 7 / 26 | 26,9 % | — | — |
| `historiaclinica.service` | 219 / 231 | 94,8 % | 50 / 74 | 67,6 % |
| `pacientes.controller` | 2 / 8 | 25,0 % | — | — |
| `pacientes.service` | 96 / 100 | 96,0 % | 20 / 28 | 71,4 % |
| `reportes.controller` | 2 / 2 | 100,0 % | — | — |
| `reportes.service` | 33 / 33 | 100,0 % | 23 / 26 | 88,5 % |
| `security` | 144 / 179 | 80,4 % | 57 / 78 | 73,1 % |
| **Total** | **937 / 1.099** | **85,3 %** | **283 / 450** | **62,9 %** |

**Lectura honesta:** los servicios, donde están las reglas de negocio, superan el 86 % de cobertura de líneas. Los controladores tienen poca cobertura porque la mayoría se prueba llamando al servicio directamente. Las pruebas HTTP cubren autenticación, cuentas, roles y documentos, pero no las rutas de citas, pacientes ni historia clínica. Para subir la cobertura de ramas, el siguiente paso es agregar pruebas HTTP de esos controladores.

---

## 5. Cómo reproducir

Con MongoDB en ejecución en `localhost:27017`:

```bash
./mvnw test
```

* Resultado por clase: `target/surefire-reports/`
* Cobertura navegable: `target/site/jacoco/index.html`; datos crudos en `target/site/jacoco/jacoco.csv`

Las pruebas usan la base `docquintero_test` y claves exclusivas de prueba (`src/test/resources/application.properties`); no tocan la base de trabajo.
