# Matriz de Requerimientos (RF y RNF)
## Sistema de Información - Consultorio Odontológico Doc Quintero

> Contenido del **Anexo 2** del Documento de Anexos del trabajo de grado.

## Requerimientos funcionales (18)

### RF-001 — Autenticación de usuarios activos

El sistema debe autenticar a los usuarios mediante correo y contraseña, permitir el acceso solo a cuentas activas y no revelar si el dato incorrecto fue el correo o la contraseña.

**Razón:** Garantizar que únicamente el Usuario del sistema con credenciales válidas y cuenta activa pueda ingresar.

**Fuente:** Historia de Usuario HU-001

**Impacto:** Sin autenticación confiable cualquier persona podría acceder a información clínica y administrativa del consultorio.

### RF-002 — Cierre de sesión

El sistema debe permitir el cierre voluntario de sesión y exigir una nueva autenticación cuando la sesión deje de ser válida.

**Razón:** Proteger la información del sistema evitando que una sesión abierta quede disponible para terceros.

**Fuente:** Historia de Usuario HU-002

**Impacto:** Sin cierre de sesión controlado, cualquier persona con acceso al dispositivo podría ver información clínica de pacientes.

### RF-003 — Registro de pacientes

El sistema debe registrar pacientes con identificación única y validar los campos obligatorios definidos en el formulario.

**Razón:** Centralizar la información de pacientes en un repositorio digital confiable, evitando duplicidad y datos incompletos.

**Fuente:** Historia de Usuario HU-003

**Impacto:** Sin este control se generan pacientes duplicados o incompletos, afectando la trazabilidad de citas e historias clínicas.

### RF-004 — Búsqueda de pacientes

El sistema debe permitir buscar pacientes por número de identificación o nombre y mostrar las coincidencias disponibles.

**Razón:** Facilitar la localización rápida de pacientes al Auxiliar de Odontología y al Odontólogo antes de agendar citas o consultar historias clínicas.

**Fuente:** Historia de Usuario HU-004

**Impacto:** Sin búsqueda eficiente el personal pierde tiempo localizando pacientes, afectando la velocidad de atención.

### RF-005 — Actualización de datos del paciente

El sistema debe actualizar los datos demográficos y de contacto de un paciente sin modificar su identificación ni su historia clínica.

**Razón:** Mantener actualizada la información de contacto de los pacientes preservando la integridad de su identificación y su historial.

**Fuente:** Historia de Usuario HU-004

**Impacto:** Datos de contacto desactualizados impiden la comunicación efectiva con el paciente para recordatorios de citas.

### RF-006 — Consulta de disponibilidad del odontólogo

El sistema debe mostrar por fecha los horarios disponibles y ocupados del odontólogo a partir de las citas registradas y los horarios configurados.

**Razón:** Proveer al Auxiliar de Odontología una vista confiable de la ocupación de la agenda en cualquier momento.

**Fuente:** Historia de Usuario HU-005

**Impacto:** Sin visibilidad de la agenda el auxiliar no puede asignar citas eficientemente, generando demoras en la atención.

### RF-007 — Programación de citas

El sistema debe registrar una cita para un paciente y odontólogo en un intervalo disponible, impidiendo solapamientos antes de confirmar.

**Razón:** Reemplazar la consulta visual sobre agenda física que generaba duplicidad de citas.

**Fuente:** Historia de Usuario HU-006

**Impacto:** Las citas duplicadas generan conflictos en la atención y afectan la experiencia del paciente y la eficiencia del consultorio.

### RF-008 — Reprogramación y cancelación de citas

El sistema debe reprogramar una cita solo a un intervalo disponible y permitir su cancelación conservando el estado del registro.

**Razón:** Gestionar los cambios en la agenda de forma controlada y trazable.

**Fuente:** Historia de Usuario HU-007

**Impacto:** Sin cancelaciones y reprogramaciones controladas los horarios liberados no quedan disponibles para nuevas citas.

### RF-009 — Consulta de citas del paciente

El sistema debe listar las citas históricas y próximas de un paciente con su fecha, hora y estado.

**Razón:** Proveer trazabilidad completa del agendamiento de cada paciente al Auxiliar de Odontología y al Odontólogo.

**Fuente:** Historia de Usuario HU-008

**Impacto:** Sin esta consulta el personal no puede verificar el historial de citas, afectando la continuidad de la atención.

### RF-010 — Creación de historia clínica

El sistema debe permitir que el Odontólogo cree una única historia clínica por paciente con los campos definidos, fecha y profesional responsable.

**Razón:** Reemplazar los registros físicos en carpetas eliminando latencia y riesgo de pérdida documental.

**Fuente:** Historia de Usuario HU-009

**Impacto:** Sin historia clínica digital el odontólogo no tiene acceso rápido a los antecedentes del paciente, comprometiendo la calidad de la atención.

### RF-011 — Consulta de historia clínica

El sistema debe permitir que el Odontólogo consulte la historia clínica de un paciente por identificación.

**Razón:** Reducir el tiempo de recuperación de información clínica frente a la búsqueda manual en carpetas físicas.

**Fuente:** Historia de Usuario HU-010

**Impacto:** Un acceso no controlado o lento a la historia clínica compromete la confidencialidad de los datos y la continuidad de la atención.

### RF-012 — Registro de evoluciones clínicas

El sistema debe agregar evoluciones a una historia clínica existente con fecha, profesional, diagnóstico, tratamiento y observaciones.

**Razón:** Garantizar la trazabilidad completa de los tratamientos realizados en el consultorio.

**Fuente:** Historia de Usuario HU-011

**Impacto:** Sin registro de evoluciones el odontólogo pierde el seguimiento de tratamientos, afectando la continuidad y calidad de la atención.

### RF-013 — Generación de reportes básicos

El sistema debe generar por rango de fechas un listado de citas por estado y la ocupación de la agenda con base en los horarios configurados.

**Razón:** Proveer al Administrador y al Odontólogo datos estructurados sobre la actividad clínica para la toma de decisiones.

**Fuente:** Historia de Usuario HU-012

**Impacto:** Sin reportes el consultorio no puede analizar patrones de cancelación ni optimizar el uso de la agenda.

### RF-014 — Registro de cuentas de usuario

El sistema debe permitir que el Administrador cree cuentas del personal con nombre, correo único, contraseña inicial y rol permitido.

**Razón:** Permitir al Administrador gestionar el equipo de trabajo del consultorio.

**Fuente:** Historia de Usuario HU-013

**Impacto:** Sin registro de usuarios el sistema no puede ser usado por el personal del consultorio.

### RF-015 — Actualización de cuentas de usuario

El sistema debe permitir que el Administrador actualice nombre y correo de una cuenta existente sin exponer su contraseña.

**Razón:** Mantener actualizada la información del personal del consultorio protegiendo sus credenciales.

**Fuente:** Historia de Usuario HU-013

**Impacto:** Sin edición de datos el administrador no puede corregir errores ni actualizar información del personal.

### RF-016 — Activación o desactivación de cuentas

El sistema debe permitir que el Administrador cambie el estado de una cuenta; una cuenta inactiva no podrá autenticarse.

**Razón:** Permitir revocar accesos sin eliminar registros cuando un empleado sale del consultorio.

**Fuente:** Historia de Usuario HU-014

**Impacto:** Sin desactivación controlada, cuentas de ex empleados permanecen activas representando un riesgo de seguridad.

### RF-017 — Protección de operaciones mediante JWT

El sistema tiene que requerir un token JWT válido en cualquier operación que no sea la de iniciar sesión.

**Motivo:** Asegurarse de que solo los usuarios autenticados realicen operaciones del sistema.

**Impacto:** Cualquiera podría acceder a información clínica y ejecutar las funciones del sistema sin esta validación.

**Fuente:** Historia de Usuario HU-010; HU-014

### RF-018 — Registro del rol de la cuenta

El sistema tiene que posibilitar que el administrador registre en una cuenta la función del miembro del personal (ya sea odontólogo, auxiliar de odontología o administrador) como un atributo informativo.

**Motivo:** Reconocer el papel que desempeña cada miembro del personal en el sistema.

**Referencia:** Historia de usuario HU-014

**Impacto:** Sin este atributo, no se puede determinar la función de cada miembro del personal registrado.

## Requerimientos no funcionales (5)

### RNF-001 — Tiempo de respuesta en consultas

Las consultas sobre la historia clínica, la disponibilidad y el paciente tienen que dar respuesta en un tiempo máximo de tres segundos, con una concurrencia de entre uno y cinco usuarios en el entorno local previsto.

**Motivo:** Un atributo de calidad que se establece con el beneficiario; después de realizar las pruebas de rendimiento, el límite se modificó de 2 a 3 segundos.

**Conexión:** RF-004; RF-006; RF-011

**Impacto:** Los tiempos de respuesta prolongados interrumpen la atención médica y frustran al personal del consultorio.

### RNF-002 — Capacidad de usuarios concurrentes

El sistema debe atender cinco sesiones concurrentes ejecutando operaciones de consulta sin errores de tiempo de espera.

**Razón:** Cantidad de usuarios internos prevista en los requisitos originales del consultorio.

**Relacionado:** RF-004; RF-006; RF-011

**Impacto:** Fallos bajo carga concurrente paralizan la operación del consultorio en horas de alta demanda.

### RNF-003 — Autenticación JWT y cifrado de datos sensibles

Todas las funciones, excepto el inicio de sesión, deben requerir un token JWT válido; las solicitudes que no contengan un token o tengan uno inválido deben ser rechazadas sin revelar información clínica. MongoDB CSFLE cifra los campos confidenciales.

**Motivo:** Para salvaguardar la confidencialidad de los datos clínicos que se han compartido con el beneficiario.

**Conexiones:** RF-001; RF-002; RF-017

**Efecto:** La información administrativa y clínica puede ser accedida sin autorización si los datos no están cifrados o la autenticación es débil.

### RNF-004 — Cifrado de contraseñas

Las contraseñas deben almacenarse mediante BCrypt con factor de costo mínimo 10 y nunca incluirse, ni como hash, en respuestas de la API.

**Razón:** Mecanismo de protección de credenciales comprometido en la carta de acuerdo con el beneficiario.

**Relacionado:** RF-001; RF-014; RF-015

**Impacto:** Contraseñas expuestas o débilmente cifradas comprometen todas las cuentas del sistema.

### RNF-005 — Cobertura mínima de pruebas unitarias

La capa de servicios del backend debe alcanzar al menos 70% de cobertura de instrucciones en la versión evaluada.

**Razón:** Meta de calidad incluida en la carta de acuerdo con el beneficiario.

**Relacionado:** Backend

**Impacto:** Una cobertura baja incrementa el riesgo de errores en producción que afecten la operación del consultorio.
