# Historias de Usuario (HU-001 a HU-014)
## Sistema de Información - Consultorio Odontológico Doc Quintero

> Contenido del **Anexo 1** del Documento de Anexos del trabajo de grado.

### HU-001 — Iniciar sesión con credenciales válidas

| Identificador | Rol | Característica/Funcionalidad | Razón/Resultado |
|---|---|---|---|
| HU-001 | Usuario del sistema | Iniciar sesión con credenciales válidas | Para entrar al sistema de manera segura a través de una sesión autenticada. |

| # | Criterio de aceptación | Contexto | Evento | Resultado/Comportamiento esperado |
|---|---|---|---|---|
| 1 | Inicio de sesión exitoso | Dado un usuario activo con correo y contraseña registrados en el sistema. | Cuando ingresa sus credenciales válidas y confirma el acceso. | Por lo tanto, el sistema comienza la sesión, genera un token de acceso JWT e ingresa a la aplicación. |
| 2 | Credenciales inválidas | Dado un usuario que introduce un correo o contraseña incorrectos. | Cuando intenta iniciar sesión con datos erróneos. | Entonces el sistema deniega el acceso mostrando un mensaje genérico sin revelar cuál campo fue incorrecto. |
| 3 | Cuenta inactiva | Dado un usuario cuya cuenta ha sido desactivada por el administrador. | Cuando intenta iniciar sesión con credenciales correctas. | Entonces el sistema deniega el acceso sin exponer información sensible sobre el estado de la cuenta. |

### HU-002 — Cerrar la sesión

| Identificador | Rol | Característica/Funcionalidad | Razón/Resultado |
|---|---|---|---|
| HU-002 | Usuario del sistema | Cerrar la sesión | Para evitar que otra persona continúe usando una sesión abierta en el mismo dispositivo. |

| # | Criterio de aceptación | Contexto | Evento | Resultado/Comportamiento esperado |
|---|---|---|---|---|
| 1 | Cierre de sesión voluntario | Dado un usuario autenticado con una sesión activa. | Cuando selecciona la opción de cerrar sesión. | Entonces el sistema invalida la sesión activa y redirige al usuario a la pantalla de inicio de sesión. |
| 2 | Expiración automática de sesión | Dado un usuario autenticado cuya sesión ha alcanzado el tiempo máximo de inactividad. | Cuando intenta acceder a cualquier función protegida. | Entonces el sistema invalida la sesión y exige una nueva autenticación antes de continuar. |

### HU-003 — Registrar un paciente

| Identificador | Rol | Característica/Funcionalidad | Razón/Resultado |
|---|---|---|---|
| HU-003 | Auxiliar de Odontología | Registrar un paciente | Para disponer de los datos básicos del paciente y poder agendar citas y asociar la atención clínica. |

| # | Criterio de aceptación | Contexto | Evento | Resultado/Comportamiento esperado |
|---|---|---|---|---|
| 1 | Registro exitoso de paciente nuevo | Dado que el auxiliar está autenticado y diligencia el formulario con una identificación no registrada previamente. | Cuando completa todos los campos obligatorios y confirma el registro. | Entonces el sistema crea el registro del paciente y lo deja disponible para consultas y agendamiento. |
| 2 | Identificación duplicada | Dado que el auxiliar intenta registrar un paciente con una identificación ya existente en el sistema. | Cuando ingresa los datos y confirma el registro. | Entonces el sistema rechaza el registro e informa al auxiliar que ya existe un paciente con esa identificación. |
| 3 | Campos obligatorios incompletos | Dado que el auxiliar no ha completado uno o más campos obligatorios del formulario. | Cuando intenta guardar el registro. | Entonces el sistema señala los campos faltantes y no crea el registro hasta que sean completados. |

### HU-004 — Buscar y actualizar los datos básicos de un paciente

| Identificador | Rol | Característica/Funcionalidad | Razón/Resultado |
|---|---|---|---|
| HU-004 | Auxiliar de Odontología | Buscar y actualizar los datos básicos de un paciente | Para mantener disponible información de identificación y contacto vigente. |

| # | Criterio de aceptación | Contexto | Evento | Resultado/Comportamiento esperado |
|---|---|---|---|---|
| 1 | Búsqueda por identificación | Dado un paciente registrado en el sistema. | Cuando el auxiliar busca por número de identificación exacto. | Entonces el sistema muestra el registro del paciente correspondiente. |
| 2 | Búsqueda por nombre | Dado que el auxiliar introduce el nombre o parte del nombre de un paciente. | Cuando ejecuta la búsqueda. | Entonces el sistema muestra todas las coincidencias disponibles ordenadas por nombre. |
| 3 | Actualización de datos válidos | Dado que el auxiliar ha localizado el paciente y modifica datos de contacto o demográficos. | Cuando guarda los cambios con datos válidos. | Entonces el sistema actualiza la información y la deja disponible en consultas posteriores. |
| 4 | Búsqueda sin resultados | Dado que el auxiliar introduce un criterio que no coincide con ningún registro. | Cuando ejecuta la búsqueda. | Entonces el sistema informa que no se encontraron pacientes con ese criterio. |

### HU-005 — Consultar la disponibilidad del odontólogo

| Identificador | Rol | Característica/Funcionalidad | Razón/Resultado |
|---|---|---|---|
| HU-005 | Auxiliar de Odontología | Consultar la disponibilidad del odontólogo | Para seleccionar un horario disponible sin necesidad de revisar una agenda física. |

| # | Criterio de aceptación | Contexto | Evento | Resultado/Comportamiento esperado |
|---|---|---|---|---|
| 1 | Visualización de disponibilidad en fecha válida | Dado que el auxiliar selecciona una fecha válida dentro del rango de atención configurado. | Cuando consulta la agenda del odontólogo para esa fecha. | Entonces el sistema muestra los intervalos ocupados y los horarios disponibles de forma diferenciada. |
| 2 | Día sin citas registradas | Dado que el auxiliar consulta una fecha en la que no hay citas programadas. | Cuando solicita la vista de disponibilidad. | Entonces el sistema muestra todos los intervalos del horario de atención como disponibles. |
| 3 | Agenda completamente ocupada | Dado que todos los intervalos del día consultado tienen citas confirmadas. | Cuando el auxiliar consulta la disponibilidad. | Entonces el sistema muestra todos los intervalos como ocupados e indica la ausencia de horarios libres. |

### HU-006 — Programar una cita para un paciente registrado

| Identificador | Rol | Característica/Funcionalidad | Razón/Resultado |
|---|---|---|---|
| HU-006 | Auxiliar de Odontología | Programar una cita para un paciente registrado | Para confirmar un horario disponible y evitar solapamientos en la agenda. |

| # | Criterio de aceptación | Contexto | Evento | Resultado/Comportamiento esperado |
|---|---|---|---|---|
| 1 | Cita registrada en horario disponible | Dado un paciente registrado y un horario disponible en la agenda del odontólogo. | Cuando el auxiliar completa los datos de la cita y confirma el registro. | Entonces el sistema registra la cita, el horario queda marcado como ocupado y la cita aparece en el historial del paciente. |
| 2 | Intento de cita en horario ocupado | Dado que el horario seleccionado ya tiene una cita confirmada para el odontólogo. | Cuando el auxiliar intenta registrar una nueva cita en ese mismo intervalo. | Entonces el sistema rechaza el registro e informa al auxiliar que el horario está ocupado, solicitando uno alternativo. |
| 3 | Paciente no registrado | Dado que el auxiliar intenta agendar una cita para un paciente cuya identificación no existe en el sistema. | Cuando confirma el registro de la cita. | Entonces el sistema impide el registro e indica que el paciente no está registrado. |

### HU-007 — Reprogramar o cancelar una cita

| Identificador | Rol | Característica/Funcionalidad | Razón/Resultado |
|---|---|---|---|
| HU-007 | Auxiliar de Odontología | Reprogramar o cancelar una cita | Para mantener la agenda actualizada ante cambios solicitados por el paciente o el consultorio. |

| # | Criterio de aceptación | Contexto | Evento | Resultado/Comportamiento esperado |
|---|---|---|---|---|
| 1 | Reprogramación a horario disponible | Dada una cita existente que el auxiliar necesita mover a un nuevo horario. | Cuando el auxiliar selecciona un nuevo intervalo disponible y confirma el cambio. | Entonces el sistema actualiza la cita con el nuevo horario, libera el anterior y lo deja disponible para nuevas citas. |
| 2 | Reprogramación a horario ocupado | Dado que el auxiliar intenta reprogramar una cita a un horario que ya está asignado. | Cuando confirma el cambio. | Entonces el sistema rechaza la reprogramación e indica que el horario destino está ocupado. |
| 3 | Cancelación de cita | Dada una cita existente que el auxiliar necesita cancelar. | Cuando selecciona la opción de cancelar y confirma la acción. | Entonces el sistema cambia el estado de la cita a cancelada, libera el intervalo y conserva el registro histórico. |

### HU-008 — Consultar las citas de un paciente

| Identificador | Rol | Característica/Funcionalidad | Razón/Resultado |
|---|---|---|---|
| HU-008 | Auxiliar de Odontología | Consultar las citas de un paciente | Para conocer el historial de citas próximas e históricas del paciente. |

| # | Criterio de aceptación | Contexto | Evento | Resultado/Comportamiento esperado |
|---|---|---|---|---|
| 1 | Consulta de citas con historial | Dado un paciente registrado que tiene citas históricas y próximas en el sistema. | Cuando el auxiliar consulta sus citas. | Entonces el sistema muestra el listado con fecha, hora y estado de cada cita registrada. |
| 2 | Paciente sin citas registradas | Dado un paciente registrado que no tiene ninguna cita asociada. | Cuando el auxiliar consulta sus citas. | Entonces el sistema muestra un mensaje indicando que no hay citas registradas para ese paciente. |

### HU-009 — Crear la historia clínica de un paciente

| Identificador | Rol | Característica/Funcionalidad | Razón/Resultado |
|---|---|---|---|
| HU-009 | Odontólogo | Crear la historia clínica de un paciente | Para registrar de forma estructurada la información inicial de la atención clínica del paciente. |

| # | Criterio de aceptación | Contexto | Evento | Resultado/Comportamiento esperado |
|---|---|---|---|---|
| 1 | Historia clínica creada exitosamente | Dado un paciente sin historia clínica previa y un odontólogo autenticado. | Cuando el odontólogo completa los campos definidos y guarda la historia. | Entonces el sistema crea la historia clínica con fecha de registro y nombre del profesional responsable. |
| 2 | Intento de crear historia duplicada | Dado un paciente que ya tiene una historia clínica registrada. | Cuando el odontólogo intenta crear una segunda historia para el mismo paciente. | Entonces el sistema impide la creación duplicada e indica que el paciente ya tiene una historia clínica activa. |
| 3 | Campos obligatorios incompletos | Dado que el odontólogo no ha completado los campos requeridos del formulario de historia. | Cuando intenta guardar la historia. | Entonces el sistema señala los campos faltantes y no registra la historia hasta que estén completos. |

### HU-010 — Consultar la historia clínica de un paciente

| Identificador | Rol | Característica/Funcionalidad | Razón/Resultado |
|---|---|---|---|
| HU-010 | Odontólogo | Consultar la historia clínica de un paciente | Para revisar antecedentes, odontograma y evoluciones durante la atención. |

| # | Criterio de aceptación | Contexto | Evento | Resultado/Comportamiento esperado |
|---|---|---|---|---|
| 1 | Consulta exitosa por odontólogo | Dado un paciente con historia clínica y un odontólogo autenticado. | Cuando el odontólogo busca la historia por número de identificación del paciente. | Entonces el sistema muestra la información clínica completa disponible para ese paciente. |
| 2 | Acceso sin sesión iniciada | En caso de que un usuario no haya iniciado sesión o tenga un token inválido. | Cuando intenta acceder al contenido de la historia clínica de un paciente. | Por lo tanto, el sistema no exhibe información clínica y deniega la solicitud (401). |
| 3 | Paciente sin historia clínica | Dado un paciente registrado que aún no tiene historia clínica creada. | Cuando el odontólogo busca su historia. | Entonces el sistema informa que el paciente no cuenta con historia clínica registrada. |

### HU-011 — Registrar una evolución clínica

| Identificador | Rol | Característica/Funcionalidad | Razón/Resultado |
|---|---|---|---|
| HU-011 | Odontólogo | Registrar una evolución clínica | Para mantener la secuencia del tratamiento y las observaciones de cada atención. |

| # | Criterio de aceptación | Contexto | Evento | Resultado/Comportamiento esperado |
|---|---|---|---|---|
| 1 | Evolución registrada correctamente | Dada una historia clínica existente y un odontólogo autenticado. | Cuando registra una evolución con todos los campos obligatorios (diagnóstico, tratamiento, observaciones). | Entonces el sistema agrega la evolución a la historia con fecha y profesional responsable, en orden cronológico. |
| 2 | Campos obligatorios incompletos en evolución | Dado que el odontólogo intenta guardar una evolución sin completar los campos requeridos. | Cuando confirma el registro. | Entonces el sistema señala los campos faltantes y no incorpora la evolución hasta que estén completos. |
| 3 | Historia clínica inexistente | Dado que el odontólogo intenta agregar una evolución a un paciente sin historia clínica. | Cuando intenta registrar la evolución. | Entonces el sistema indica que debe crearse primero la historia clínica del paciente. |

### HU-012 — Consultar un reporte de citas por periodo

| Identificador | Rol | Característica/Funcionalidad | Razón/Resultado |
|---|---|---|---|
| HU-012 | Administrador u Odontólogo | Consultar un reporte de citas por periodo | Para revisar el estado de las citas y el nivel de ocupación de la agenda en un rango de fechas. |

| # | Criterio de aceptación | Contexto | Evento | Resultado/Comportamiento esperado |
|---|---|---|---|---|
| 1 | Reporte generado en rango válido | Dado un rango de fechas válido con citas registradas. | Cuando el informe es creado por el usuario que ha sido autenticado. | Entonces el sistema muestra el listado de citas clasificadas por estado y el porcentaje de ocupación calculado. |
| 2 | Rango sin datos | Dado un rango de fechas en el que no hay citas registradas. | Cuando el usuario genera el reporte. | Entonces el sistema informa que no hay citas para el periodo seleccionado. |
| 3 | Acceso sin sesión iniciada | En caso de que un usuario no haya iniciado sesión o tenga un token inválido. | Cuando intenta acceder al módulo de reportes. | Por lo tanto, el sistema no muestra datos del reporte y, en su lugar, niega la solicitud (401). |

### HU-013 — Registrar y actualizar cuentas del personal

| Identificador | Rol | Característica/Funcionalidad | Razón/Resultado |
|---|---|---|---|
| HU-013 | Administrador | Registrar y actualizar cuentas del personal | Para habilitar el acceso de las personas que operan el sistema. |

| # | Criterio de aceptación | Contexto | Evento | Resultado/Comportamiento esperado |
|---|---|---|---|---|
| 1 | Cuenta creada exitosamente | Dado un administrador autenticado que diligencia los datos de un nuevo usuario con correo único. | Cuando confirma el registro con datos válidos. | Entonces el sistema crea la cuenta, almacena la contraseña de forma segura y la deja lista para ser usada. |
| 2 | Correo duplicado al registrar | Dado que el administrador intenta crear una cuenta con un correo ya registrado. | Cuando confirma el registro. | Entonces el sistema rechaza la creación e indica que el correo ya está asociado a otra cuenta. |
| 3 | Actualización de datos del personal | Dado un administrador que modifica nombre o correo de una cuenta existente. | Cuando guarda los cambios con datos válidos. | Entonces el sistema actualiza la información sin exponer ni sobrescribir la contraseña actual. |

### HU-014 — Asignar un rol y activar o desactivar una cuenta

| Identificador | Rol | Característica/Funcionalidad | Razón/Resultado |
|---|---|---|---|
| HU-014 | Administrador | Asignar un rol y activar o desactivar una cuenta | Para determinar la función del personal y conservar al día el estado de acceso de su cuenta. |

| # | Criterio de aceptación | Contexto | Evento | Resultado/Comportamiento esperado |
|---|---|---|---|---|
| 1 | Asignación de rol permitido | Dado un administrador autenticado que selecciona una cuenta existente. | Cuando asigna uno de los tres roles permitidos (Administrador, Odontólogo, Auxiliar). | Entonces, el sistema anota el rol asignado como un atributo de la cuenta. |
| 2 | Desactivación de cuenta | Dado un administrador que cambia el estado de una cuenta a inactiva. | Cuando guarda el cambio. | Entonces el sistema marca la cuenta como inactiva y el usuario no puede autenticarse mientras permanezca en ese estado. |
| 3 | Reactivación de cuenta | Dado un administrador que reactiva una cuenta previamente desactivada. | Cuando guarda el cambio de estado a activo. | Entonces el sistema reactiva la cuenta y el usuario puede volver a autenticarse con sus credenciales. |
| 4 | Modificación sin sesión iniciada | Dado un usuario sin sesión iniciada. | Cuando intenta modificar una cuenta de usuario. | Por lo tanto, el sistema niega la solicitud debido a que no está autenticada (401). |
