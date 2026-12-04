# Plan de Pruebas del Sistema
## Consultorio Odontológico Doc Quintero

### 1. Alcance
Validar el correcto funcionamiento de los módulos de Autenticación, Gestión de Pacientes, Agendamiento de Citas, Historia Clínica Electrónica y Reportes, garantizando los atributos de calidad definidos en la tesis (Seguridad, Disponibilidad, Mantenibilidad y Rendimiento).

---

### 2. Tipos de Pruebas Contemplados
1. **Pruebas Unitarias:** Ejecutadas sobre las capas de servicio y controladores usando JUnit 5 y Mockito, con medición de cobertura mediante JaCoCo.
2. **Pruebas de Integración:** Verificación de flujos end-to-end de autenticación JWT y persistencia en MongoDB.
3. **Pruebas de Seguridad:** BCrypt, tokens JWT, control de acceso por rol por HTTP, cifrado MongoDB CSFLE y filtro anti-inyección NoSQL. Detalle en `pruebas/seguridad/`.
4. **Pruebas de Rendimiento:** Verificación de tiempos de respuesta de las consultas con 1 a 5 usuarios concurrentes (RNF-001, RNF-002) con Apache JMeter. Plan en `pruebas/rendimiento/`.
5. **Pruebas de Aceptación:** Validación operativa con el odontólogo y la auxiliar administrativa.

---

### 3. Matriz de Trazabilidad (Historias de Usuario vs. Pruebas)

La trazabilidad completa por caso de prueba (CP-AUTH, CP-PAC, CP-CIT, CP-HC, CP-ODON, CP-PERIO, CP-REP, CP-USER) es la del Anexo 16. Las clases y métodos que cita existen y su resultado está en [`pruebas/unitarias/reporte-unitarias.md`](../unitarias/reporte-unitarias.md), sección 2.

| Historia | Criterios verificados | Pruebas automatizadas | Verificación manual |
|---|---|---|---|
| **HU-001** Iniciar sesión | Sesión con JWT; mensaje genérico ante credenciales inválidas o cuenta inactiva | `AuthServiceTest`, `GestionCuentasHttpIntegrationTest` | Pantalla de ingreso |
| **HU-002** Cerrar sesión | Cierre voluntario; 401 con token inválido o vencido; cierre por inactividad (30 min) | `GestionCuentasHttpIntegrationTest` (401) | Cierre voluntario y por inactividad en el navegador |
| **HU-003** Registrar paciente | Identificación única; campos obligatorios | `PacienteServiceTest` | — |
| **HU-004** Buscar y actualizar paciente | Búsqueda por número exacto (campo cifrado determinístico) y por nombre ordenada; sin resultados; actualización | `PacienteServiceTest`, `CsfleIntegrationTest` | — |
| **HU-005** Disponibilidad | Intervalos libres y ocupados diferenciados según el horario configurado | `CitaServiceTest.testDisponibilidadExcluyeHorasOcupadas`, `HorarioServiceTest` | Agenda del día en *Agendar cita* |
| **HU-006** Programar cita | Sin solapamientos; paciente debe existir; dentro del horario | `CitaServiceTest`, `CitaDuplicidadIntegrationTest` (5 intentos simultáneos), `CitaConcurrenciaIntegrationTest` | — |
| **HU-007** Reprogramar o cancelar | Reprogramar solo a horario libre; cancelar conserva el registro | `CitaServiceTest` | — |
| **HU-008** Citas de un paciente | Listado con fecha, hora y estado; paciente sin citas | `DocQuinteroBackendApplicationTests.contextLoads` | Pantalla *Ver citas* |
| **HU-009** Crear historia clínica | Una por paciente; fecha y profesional responsable; campos obligatorios | `HistoriaClinicaServiceTest` | — |
| **HU-010** Consultar historia clínica | Consulta por paciente; 401 sin sesión; paciente sin historia | `HistoriaClinicaServiceTest`, `ControlAccesoPorRolHttpTest` | — |
| **HU-011** Registrar evolución | Diagnóstico, tratamiento y observaciones obligatorios; orden cronológico; exige historia | `EvolucionServiceTest`, `OdontogramaServiceTest`, `PeriodontogramaServiceTest` | — |
| **HU-012** Reporte por periodo | Citas por estado y porcentaje de ocupación; rango sin datos; 401 sin sesión | `ReporteServiceTest.testObtenerResumen`, `ControlAccesoPorRolHttpTest` | — |
| **HU-013** Registrar y actualizar cuentas | Correo único; contraseña con BCrypt; actualización sin exponer la contraseña | `AuthServiceTest`, `UsuarioServiceTest`, `GestionCuentasHttpIntegrationTest` | — |
| **HU-014** Rol y estado de la cuenta | Un solo rol de tres permitidos; desactivar y reactivar; 401 sin sesión | `UsuarioServiceTest`, `GestionCuentasHttpIntegrationTest` | — |
