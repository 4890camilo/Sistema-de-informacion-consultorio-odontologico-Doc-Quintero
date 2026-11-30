# Informe de Pruebas Automatizadas y Cobertura
## Proyecto de Grado: Sistema de Información para el Consultorio Odontológico Doc Quintero

**Programa:** Ingeniería de Sistemas
**Autores:** Juan Camilo Espitia Sandoval, Juan Diego Olarte Ramírez
**Fecha de ejecución:** 30/11/2026
**Entorno:** Java 17, Spring Boot 3.2.0, JUnit 5.10, Mockito 5.7, JaCoCo 0.8.11, Maven Surefire 3.2.5, MongoDB local

> Todos los números salen de `./mvnw.cmd clean verify` (raíz del repositorio), de los reportes de Surefire (`producto/backend/target/surefire-reports/`) y de JaCoCo (`producto/backend/target/site/jacoco/jacoco.csv`). Este archivo se genera a partir de esos reportes.

---

## 1. Resumen

| Indicador | Resultado |
|---|---|
| Pruebas ejecutadas | **121** |
| Fallos / errores | **0** |
| Omitidas | **0** |
| Pruebas nombradas en el Anexo 16 presentes y aprobadas | **47 de 47** |
| Cobertura de instrucciones, capa de servicios (RNF-005, mínimo 70 %) | **82,0 %** (4.046 de 4.935 instrucciones) |
| Cobertura de instrucciones, todo el código (incluye `config` y `security`) | **79,2 %** |
| Cobertura de líneas, todo el código | **81,9 %** |

JaCoCo solo excluye `model`, `dto` y la clase de arranque. `config` y `security` sí se miden.

---

## 2. Pruebas del Anexo 16 (trazabilidad con las historias de usuario)

Cada clase y método que cita la tabla de trazabilidad del Anexo 16 existe en `producto/backend/src/test/java` y se ejecutó en esta corrida:

| Clase | Método | Resultado |
|---|---|---|
| `AuthServiceTest` | `testAuthenticateUserExitoso` | Aprobada |
| `AuthServiceTest` | `testAuthenticateUserCredencialesInvalidas` | Aprobada |
| `AuthServiceTest` | `testRegisterUserExitoso` | Aprobada |
| `AuthServiceTest` | `testRegisterUserEmailYaExiste` | Aprobada |
| `AuthServiceTest` | `testGetCurrentUser` | Aprobada |
| `CitaServiceTest` | `testListarTodas` | Aprobada |
| `CitaServiceTest` | `testCrearCita` | Aprobada |
| `CitaServiceTest` | `testCrearCitaConflictoHorario` | Aprobada |
| `CitaServiceTest` | `testCrearCitaFechaPasada` | Aprobada |
| `CitaServiceTest` | `testObtenerPorIdExitoso` | Aprobada |
| `CitaServiceTest` | `testObtenerPorIdNoExiste` | Aprobada |
| `CitaServiceTest` | `testReprogramarExitoso` | Aprobada |
| `CitaServiceTest` | `testReprogramarFechaPasada` | Aprobada |
| `CitaServiceTest` | `testCambiarEstadoExitoso` | Aprobada |
| `CitaServiceTest` | `testCancelarCitaExitoso` | Aprobada |
| `CitaServiceTest` | `testActualizarCitaExitoso` | Aprobada |
| `CitaDuplicidadIntegrationTest` | `testCincoIntentosDeDuplicidadRechazados` | Aprobada |
| `DocQuinteroBackendApplicationTests` | `contextLoads` | Aprobada |
| `HistoriaClinicaServiceTest` | `testCrearHistoriaClinicaExitoso` | Aprobada |
| `HistoriaClinicaServiceTest` | `testCrearHistoriaClinicaDuplicada` | Aprobada |
| `HistoriaClinicaServiceTest` | `testObtenerPorPacienteExitoso` | Aprobada |
| `HistoriaClinicaServiceTest` | `testObtenerPorPacienteNoExiste` | Aprobada |
| `OdontogramaServiceTest` | `testListarVersiones` | Aprobada |
| `OdontogramaServiceTest` | `testObtenerActualExitoso` | Aprobada |
| `OdontogramaServiceTest` | `testObtenerActualNoExiste` | Aprobada |
| `OdontogramaServiceTest` | `testCrearNuevaVersionInicial` | Aprobada |
| `OdontogramaServiceTest` | `testCrearNuevaVersionIncremental` | Aprobada |
| `OdontogramaServiceTest` | `testAnularVersionExitoso` | Aprobada |
| `OdontogramaServiceTest` | `testAnularVersionNoExiste` | Aprobada |
| `PeriodontogramaServiceTest` | `testListarControles` | Aprobada |
| `PeriodontogramaServiceTest` | `testObtenerActualExitoso` | Aprobada |
| `PeriodontogramaServiceTest` | `testObtenerActualNoExiste` | Aprobada |
| `PeriodontogramaServiceTest` | `testCrearNuevoControlCalculoNic` | Aprobada |
| `PeriodontogramaServiceTest` | `testCrearNuevoControlPiezaAusente` | Aprobada |
| `PeriodontogramaServiceTest` | `testAnularControlExitoso` | Aprobada |
| `PeriodontogramaServiceTest` | `testAnularControlNoExiste` | Aprobada |
| `PacienteServiceTest` | `testCrearPacienteExitoso` | Aprobada |
| `PacienteServiceTest` | `testCrearPacienteDuplicado` | Aprobada |
| `PacienteServiceTest` | `testCrearPacienteFechaNacimientoFutura` | Aprobada |
| `PacienteServiceTest` | `testListarConFiltro` | Aprobada |
| `PacienteServiceTest` | `testListarTodos` | Aprobada |
| `PacienteServiceTest` | `testObtenerPorIdExitoso` | Aprobada |
| `PacienteServiceTest` | `testObtenerPorIdNoEncontrado` | Aprobada |
| `PacienteServiceTest` | `testActualizarPacienteExitoso` | Aprobada |
| `PacienteServiceTest` | `testActualizarPacienteFechaNacimientoFutura` | Aprobada |
| `PacienteServiceTest` | `testDesactivarPaciente` | Aprobada |
| `ReporteServiceTest` | `testObtenerResumen` | Aprobada |

Notas sobre tres casos:
* **CP-CIT-05** (`CitaDuplicidadIntegrationTest.testCincoIntentosDeDuplicidadRechazados`): lanza los 5 intentos **al mismo tiempo** desde 5 hilos contra MongoDB real. Los 5 se rechazan y en la base queda una sola cita.
* **CP-CIT-13** (`DocQuinteroBackendApplicationTests.contextLoads`): además de levantar el contexto, verifica la HU-008. Consulta las citas de un paciente, con sus históricas y próximas y su fecha, hora y estado, y comprueba que un paciente sin citas recibe una lista vacía.
* **CP-REP-01** (`ReporteServiceTest.testObtenerResumen`): verifica las citas clasificadas por estado y el porcentaje de ocupación calculado con los horarios configurados (HU-012, RF-013).

---

## 3. Tipos de prueba

| Tipo | Qué verifica | Clases |
|---|---|---|
| Unitarias (Mockito) | La lógica de cada servicio, aislada de la base de datos | `AuthServiceTest`, `UsuarioServiceTest`, `CitaServiceTest`, `HorarioServiceTest`, `EvolucionServiceTest`, `HistoriaClinicaServiceTest`, `OdontogramaServiceTest`, `PeriodontogramaServiceTest`, `PlanTratamientoServiceTest`, `PacienteServiceTest`, `ReporteServiceTest`, `TemplateServiceTest`, `EncryptionServiceTest` |
| Seguridad: CSFLE (MongoDB real) | Que los campos marcados se guardan como BinData cifrado (subtipo 6), se leen en claro y se pueden buscar por igualdad (determinístico) | `CsfleIntegrationTest` |
| Seguridad: anti-inyección NoSQL (HTTP) | Que se rechazan operadores `$` en el cuerpo y en los parámetros de cualquier endpoint | `AntiInyeccionNoSqlHttpTest` |
| Integración por HTTP (MockMvc + MongoDB) | La cadena completa: filtro JWT, permisos por rol, controladores, manejo de errores y base real | `GestionCuentasHttpIntegrationTest`, `ControlAccesoPorRolHttpTest`, `DocumentosHttpIntegrationTest` |
| Integración (MongoDB) | Reglas de agenda, migración al modelo del Anexo 8 con CSFLE y vínculo de odontogramas | `CitaDuplicidadIntegrationTest`, `MigracionModeloDatosIntegrationTest`, `VinculacionHistoriaIntegrationTest`, `DocQuinteroBackendApplicationTests` |
| Concurrencia (MongoDB) | 10 hilos intentan agendar la misma hora y solo uno lo logra; 5 intentos simultáneos sobre una hora ocupada se rechazan | `CitaConcurrenciaIntegrationTest`, `CitaDuplicidadIntegrationTest` |

---

## 4. Detalle por clase de prueba

| Clase | Pruebas | Fallos | Tiempo (s) |
|---|---:|---:|---:|
| `DocQuinteroBackendApplicationTests` | 1 | 0 | 0,03 |
| `auth.GestionCuentasHttpIntegrationTest` | 6 | 0 | 7,21 |
| `auth.service.AuthServiceTest` | 5 | 0 | 0,77 |
| `auth.service.UsuarioServiceTest` | 10 | 0 | 0,04 |
| `citas.CitaConcurrenciaIntegrationTest` | 1 | 0 | 1,38 |
| `citas.CitaDuplicidadIntegrationTest` | 1 | 0 | 0,11 |
| `citas.service.CitaServiceTest` | 19 | 0 | 0,24 |
| `citas.service.HorarioServiceTest` | 4 | 0 | 0,02 |
| `config.ControlAccesoPorRolHttpTest` | 3 | 0 | 0,45 |
| `config.MigracionModeloDatosIntegrationTest` | 1 | 0 | 0,25 |
| `documentos.DocumentosHttpIntegrationTest` | 2 | 0 | 0,16 |
| `documentos.TemplateServiceTest` | 2 | 0 | 0,01 |
| `historiaclinica.VinculacionHistoriaIntegrationTest` | 2 | 0 | 0,07 |
| `historiaclinica.service.EvolucionServiceTest` | 8 | 0 | 0,13 |
| `historiaclinica.service.HistoriaClinicaServiceTest` | 5 | 0 | 0,05 |
| `historiaclinica.service.OdontogramaServiceTest` | 7 | 0 | 0,07 |
| `historiaclinica.service.PeriodontogramaServiceTest` | 8 | 0 | 0,07 |
| `historiaclinica.service.PlanTratamientoServiceTest` | 8 | 0 | 0,07 |
| `pacientes.service.PacienteServiceTest` | 11 | 0 | 0,01 |
| `reportes.service.ReporteServiceTest` | 4 | 0 | 0,01 |
| `security.AntiInyeccionNoSqlHttpTest` | 3 | 0 | 0,15 |
| `security.CsfleIntegrationTest` | 2 | 0 | 0,05 |
| `security.EncryptionServiceTest` | 8 | 0 | 0,01 |
| **Total** | **121** | **0** | |

---

## 5. Cobertura de la capa de servicios (instrucciones)

| Clase de servicio | Instrucciones cubiertas | Cobertura |
|---|---:|---:|
| `AuthService` | 121 / 121 | 100,0 % |
| `ReporteService` | 376 / 381 | 98,7 % |
| `TemplateService` | 102 / 104 | 98,1 % |
| `PeriodontogramaService` | 174 / 179 | 97,2 % |
| `VinculacionHistoriaService` | 120 / 127 | 94,5 % |
| `EvolucionService` | 261 / 287 | 90,9 % |
| `OdontogramaService` | 135 / 149 | 90,6 % |
| `UsuarioService` | 202 / 230 | 87,8 % |
| `PlanTratamientoService` | 328 / 377 | 87,0 % |
| `PacienteService` | 438 / 508 | 86,2 % |
| `AgendaBloqueoService` | 93 / 108 | 86,1 % |
| `HorarioService` | 356 / 416 | 85,6 % |
| `DocumentoService` | 257 / 331 | 77,6 % |
| `CitaService` | 859 / 1119 | 76,8 % |
| `HistoriaClinicaService` | 153 / 235 | 65,1 % |
| `ResumenHistoriaService` | 71 / 263 | 27,0 % |
| **Total capa de servicios** | **4.046 / 4.935** | **82,0 %** |

---

## 6. Cómo reproducir

Con MongoDB en ejecución en `localhost:27017`, desde la raíz del repositorio:

```powershell
.\mvnw.cmd clean verify
.\mvnw.cmd surefire-report:report-only -pl producto/backend
```

* Resultado por clase: `producto/backend/target/surefire-reports/` (HTML en `producto/backend/target/site/surefire-report.html`).
* Cobertura navegable: `producto/backend/target/site/jacoco/index.html`.

Las pruebas usan la base `docquintero_test` y claves exclusivas de prueba (`producto/backend/src/test/resources/application.properties`); no tocan la base de trabajo.
