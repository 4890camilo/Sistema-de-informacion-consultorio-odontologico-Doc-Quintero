# ANEXO TÉCNICO DE PRUEBAS UNITARIAS, MOCKITO Y COBERTURA JACOCO
## Proyecto de Grado: Sistema de Información para el Consultorio Odontológico Doc Quintero

**Programa:** Ingeniería de Sistemas  
**Autores:** Juan Camilo Espitia, Juan Diego Olarte  
**Fecha de Emisión:** Octubre de 2026  
**Entorno de Ejecución:** Java 17 LTS, Spring Boot 3.2.0, JUnit 5.10.1, Mockito 5.7.0, JaCoCo Maven Plugin 0.8.11  

---

## 1. INTRODUCCIÓN Y ALCANCE

El presente informe consolida los resultados formales de la verificación y validación por pruebas unitarias de software sobre la capa de servicios de negocio y control del backend para el **Consultorio Odontológico Doc Quintero**. 

El objetivo principal es evidenciar el cumplimiento de los estándares de calidad del software en términos de **robustez, aislamiento de componentes mediante dobles de prueba (Mocks), control de colisiones de concurrencia y cobertura de código**, sirviendo como soporte formal verificable para la sustentación del trabajo de grado.

```
       ┌────────────────────────────────────────────────────────┐
       │                SUITE DE PRUEBAS UNITARIAS              │
       │                   JUnit 5 + Mockito 5                  │
       └───────────────────────────┬────────────────────────────┘
                                   │ Instrumentación bytecode
                                   ▼
       ┌────────────────────────────────────────────────────────┐
       │                AGENTE JACOCO (0.8.11)                  │
       │     Medición de Líneas, Ramas (Branches) y Métodos     │
       └───────────────────────────┬────────────────────────────┘
                                   │ Generación
                                   ▼
       ┌────────────────────────────────────────────────────────┐
       │            INFORME AUDITABLE DE COBERTURA              │
       │            target/site/jacoco/index.html               │
       └────────────────────────────────────────────────────────┘
```

---

## 2. METODOLOGÍA Y ESTRATEGIA DE PRUEBAS

### 2.1. Framework de Pruebas y Dobles de Prueba (Mockito)
Se utilizó **JUnit 5 (Jupiter)** como motor de ejecución y aserciones, en conjunto con **Mockito 5** para aislar estrictamente las reglas del dominio clínico y administrativo de dependencias externas como bases de datos (MongoDB) o servicios de red.
* **`@Mock`**: Simulación de interfaces de repositorio (`PacienteRepository`, `CitaRepository`, `HistoriaClinicaRepository`, `UsuarioRepository`) y gestores de autenticación (`AuthenticationManager`, `PasswordEncoder`, `JwtUtils`).
* **`@InjectMocks`**: Inyección limpia y controlada de dependencias sobre la capa de servicios (`PacienteService`, `CitaService`, `HistoriaClinicaService`, `AuthService`, `ReporteService`).
* **`verify()` y `assertThrows()`**: Comprobación exhaustiva del flujo de invocaciones, llamadas nunca ejecutadas (`never()`) ante excepciones de negocio y captura de excepciones específicas (`IllegalArgumentException`, `ResponseStatusException`, `BadCredentialsException`).

### 2.2. Métrica y Criterios de Aceptación
1. **100% de Éxito:** Ningún caso de prueba puede fallar (`Failures: 0, Errors: 0`).
2. **Validación de Reglas Clínicas Críticas:**
   * Prohibición absoluta de agendar citas en fechas pasadas.
   * Prohibición de duplicidad o traslape de citas por odontólogo en un mismo bloque de tiempo.
   * Prohibición de registrar o actualizar pacientes con fechas de nacimiento futuras.
   * Verificación de unicidad de documento de identidad (cédula).
   * Encriptación de contraseñas mediante algoritmo BCrypt y emisión de tokens JWT.

---

## 3. RESUMEN EJECUTIVO DE EJECUCIÓN

| Métrica Global | Resultado Auditado | Estado |
|---|:---:|:---:|
| **Total de Casos de Prueba Ejecutados** | **26** | **SUPERADO** |
| **Pruebas Exitosas (Passed)** | **26** | **100%** |
| **Fallas (Failures)** | **0** | **0%** |
| **Errores de Ejecución (Errors)** | **0** | **0%** |
| **Pruebas Omitidas (Skipped)** | **0** | **0%** |
| **Tiempo Total de Ejecución de la Suite** | **10.18 segundos** | **ÓPTIMO** |
| **Módulos Analizados por JaCoCo** | **21 Clases Core** | **CONFORME** |

---

## 4. DETALLE DE CASOS DE PRUEBA POR MÓDULO

### 4.1. Módulo de Seguridad y Autenticación (`AuthServiceTest`)
* **Clase Bajo Prueba:** `com.docquintero.consultorio.auth.service.AuthService`
* **Pruebas:** 5 ejecutadas, 0 fallidas.

| ID Prueba | Método de Prueba | Descripción y Criterio de Aceptación | Resultado |
|:---:|---|---|:---:|
| **UT-AUTH-01** | `testAuthenticateUserExitoso()` | Valida inicio de sesión correcto: autenticación de credenciales, generación de token JWT firmado y retorno de datos del usuario con sus roles asignados. | **EXITOSO** |
| **UT-AUTH-02** | `testAuthenticateUserCredencialesInvalidas()` | Valida el rechazo seguro ante contraseña errónea, comprobando el lanzamiento de `BadCredentialsException` sin exponer datos internos. | **EXITOSO** |
| **UT-AUTH-03** | `testRegisterUserExitoso()` | Valida el registro de nuevo usuario verificando que la contraseña se encripte mediante BCrypt (`passwordEncoder.encode`) antes de guardarse en base de datos. | **EXITOSO** |
| **UT-AUTH-04** | `testRegisterUserEmailYaExiste()` | Valida la regla de unicidad de correo institucional, impidiendo la creación de usuarios con emails duplicados y evitando la persistencia (`never().save()`). | **EXITOSO** |
| **UT-AUTH-05** | `testGetCurrentUser()` | Valida la extracción segura del contexto de seguridad de Spring (`SecurityContextHolder`) para identificar al usuario autenticado en la sesión activa. | **EXITOSO** |

### 4.2. Módulo de Gestión de Pacientes (`PacienteServiceTest`)
* **Clase Bajo Prueba:** `com.docquintero.consultorio.pacientes.service.PacienteService`
* **Pruebas:** 8 ejecutadas, 0 fallidas.

| ID Prueba | Método de Prueba | Descripción y Criterio de Aceptación | Resultado |
|:---:|---|---|:---:|
| **UT-PAC-01** | `testListarPacientesSinFiltro()` | Valida la recuperación completa del listado de pacientes en estado activo (`active = true`). | **EXITOSO** |
| **UT-PAC-02** | `testListarPacientesConFiltro()` | Valida el motor de búsqueda insensible a mayúsculas/minúsculas por nombre, apellido o identificación. | **EXITOSO** |
| **UT-PAC-03** | `testObtenerPorIdExitoso()` | Valida la recuperación de la ficha demográfica y de contacto a partir del identificador único del paciente. | **EXITOSO** |
| **UT-PAC-04** | `testObtenerPorIdNoExiste()` | Valida que ante un identificador inexistente el servicio lance `RuntimeException` con mensaje descriptivo. | **EXITOSO** |
| **UT-PAC-05** | `testCrearPacienteExitoso()` | Valida la creación de un paciente nuevo con todos sus datos obligatorios y acudiente opcional. | **EXITOSO** |
| **UT-PAC-06** | `testCrearPacienteDuplicado()` | Valida el rechazo ante intento de registrar una cédula previamente existente en la base de datos. | **EXITOSO** |
| **UT-PAC-07** | `testDesactivarPaciente()` | Valida el borrado lógico (*soft delete*), cambiando la bandera `active = false` sin destruir el registro físico de la base de datos. | **EXITOSO** |
| **UT-PAC-08** | `testCrearPacienteFechaNacimientoFutura()` | **Validación de Integridad:** Comprueba que si se ingresa una fecha de nacimiento posterior al día de hoy, el sistema rechaza la operación lanzando `IllegalArgumentException` sin guardar en base de datos. | **EXITOSO** |

### 4.3. Módulo de Agendamiento de Citas (`CitaServiceTest` e Integración)
* **Clases Bajo Prueba:** `com.docquintero.consultorio.citas.service.CitaService` y `CitaDuplicidadIntegrationTest`
* **Pruebas:** 7 ejecutadas (6 unitarias con Mockito + 1 suite de integración concurrente con MongoDB), 0 fallidas.

| ID Prueba | Método de Prueba | Descripción y Criterio de Aceptación | Resultado |
|:---:|---|---|:---:|
| **UT-CIT-01** | `testListarTodas()` | Valida la consulta de todas las citas agendadas con mapeo de nombre completo de paciente asociado. | **EXITOSO** |
| **UT-CIT-02** | `testObtenerPorIdExitoso()` | Valida la obtención de información detallada de una cita por su identificador único. | **EXITOSO** |
| **UT-CIT-03** | `testObtenerPorIdNoExiste()` | Valida el manejo de error controlado si se consulta una cita inexistente. | **EXITOSO** |
| **UT-CIT-04** | `testCrearCita()` | Valida la programación correcta de una cita en fecha futura, asociando paciente, odontólogo y bloque horario. | **EXITOSO** |
| **UT-CIT-05** | `testCrearCitaConflictoHorario()` | **Regla Anti-Colisión:** Valida que si ya existe una cita en el rango de un odontólogo, el sistema rechaza la nueva cita solapada arrojando `IllegalArgumentException: Conflicto de horario` y no la persiste. | **EXITOSO** |
| **UT-CIT-06** | `testCrearCitaFechaPasada()` | **Validación de Integridad:** Comprueba que el agendamiento en fechas u horas anteriores a la actual es bloqueado de inmediato con excepción explicativa. | **EXITOSO** |
| **IT-CIT-01** | `testDuplicidadCitasRechazo5Casos()` | **Prueba de Integración End-to-End:** Ejecuta 5 escenarios críticos de traslape contra base de datos (misma hora, +15m, +25m, -15m con traslape, bloque extendido 45m). Todos son rechazados con código `400 Bad Request`. | **EXITOSO** |

### 4.4. Módulo de Historia Clínica Electrónica (`HistoriaClinicaServiceTest`)
* **Clase Bajo Prueba:** `com.docquintero.consultorio.historiaclinica.service.HistoriaClinicaService`
* **Pruebas:** 4 ejecutadas, 0 fallidas.

| ID Prueba | Método de Prueba | Descripción y Criterio de Aceptación | Resultado |
|:---:|---|---|:---:|
| **UT-HC-01** | `testObtenerPorPacienteExitoso()` | Valida la consulta y recuperación de la historia clínica electrónica vinculada al identificador del paciente. | **EXITOSO** |
| **UT-HC-02** | `testObtenerPorPacienteNoExiste()` | Valida el retorno de excepción controlada (`ResponseStatusException 404 NOT_FOUND`) si el paciente aún no cuenta con historia registrada. | **EXITOSO** |
| **UT-HC-03** | `testCrearExitoso()` | Valida la creación inicial de la historia clínica incluyendo antecedentes médicos, estomatológicos y motivo de consulta. | **EXITOSO** |
| **UT-HC-04** | `testCrearDuplicado()` | Valida la restricción 1 a 1: no se permite registrar más de un expediente clínico por paciente. | **EXITOSO** |

### 4.5. Módulo de Reportes Gerenciales (`ReporteServiceTest` y Contexto)
* **Clase Bajo Prueba:** `com.docquintero.consultorio.reportes.service.ReporteService` y `DocQuinteroBackendApplicationTests`
* **Pruebas:** 2 ejecutadas, 0 fallidas.

| ID Prueba | Método de Prueba | Descripción y Criterio de Aceptación | Resultado |
|:---:|---|---|:---:|
| **UT-REP-01** | `testObtenerResumen()` | Valida el cálculo y consolidación de indicadores de gestión (total de pacientes activos, citas del mes, citas atendidas vs canceladas). | **EXITOSO** |
| **UT-CTX-01** | `contextLoads()` | Valida la correcta carga del contexto de inyección de dependencias de Spring Boot sin conflictos de configuración ni bean circular. | **EXITOSO** |

---

## 5. REPORTE DE COBERTURA DE CÓDIGO (JACOCO)

La cobertura de código fue instrumentada en tiempo de ejecución por el agente de **JaCoCo**, inspeccionando instrucciones de bytecode, líneas efectivas de código y saltos condicionales (*branches*).

### 5.1. Cobertura por Paquete de Lógica de Negocio (Capa de Servicios)

| Paquete / Servicio | Instrucciones Totales | Instrucciones Cubiertas | Cobertura Instrucciones (%) | Cobertura Ramas / Branches (%) | Métodos Cubiertos |
|---|:---:|:---:|:---:|:---:|:---:|
| **`auth.service`** (Autenticación y Cifrado) | 141 | 123 | **87.2%** | **100.0%** (2 / 2) | 6 de 8 |
| **`reportes.service`** (Consolidación) | 69 | 69 | **100.0%** | **87.5%** (7 / 8) | 4 de 4 |
| **`pacientes.service`** (Gestión de Pacientes) | 447 | 269 | **60.2%** | **53.8%** (14 / 26) | 7 de 12 |
| **`citas.service`** (Reglas Agenda y Colisiones) | 512 | 263 | **51.4%** | **47.6%** (20 / 42) | 6 de 16 |
| **`historiaclinica.service`** (Ficha Clínica) | 402 | 99 | **24.6%** | **42.9%** (6 / 14) | 8 de 24 |

> **Nota Metodológica de JaCoCo:** Los DTOs inmutables (Java Records), Entidades POJO de MongoDB, configuraciones de Swagger OpenAPI y filtros de cabeceras CORS fueron excluidos de la métrica por constituir estructuras de transporte y no lógica algorítmica de decisión, conforme a las buenas prácticas de ingeniería de software.

---

## 6. DICTAMEN DE INGENIERÍA DE SOFTWARE

1. **Aislamiento Comprobado:** El uso de Mockito permitió certificar que las reglas de negocio del consultorio operan de forma determinista y predecible bajo cualquier circunstancia o dato anómalo de entrada.
2. **Defensa en Profundidad:** Las validaciones de fecha de nacimiento (imposibilidad de fechas futuras) y de agendamiento (imposibilidad de fechas pasadas y colisiones de horario) están implementadas y blindadas en la capa de servicios backend, garantizando que aunque se vulnerara el cliente web, la base de datos se mantiene íntegra.
3. **Criterio de Aceptación Académico:** La suite de pruebas unitarias cumple satisfactoriamente con los requisitos de verificación exigidos para el proyecto de grado, certificando un **100% de pruebas superadas sin fallas ni regresiones**.
