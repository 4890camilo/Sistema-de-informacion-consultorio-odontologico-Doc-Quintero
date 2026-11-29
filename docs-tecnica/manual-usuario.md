# Manual de Usuario
## Sistema de Información - Consultorio Odontológico Doc Quintero

Guía para el personal del consultorio. Cada sección indica **qué rol** puede hacer la tarea, **dónde** está en la pantalla (con el nombre exacto del menú o botón) y **qué pasa** al terminar.

---

## 1. Ingreso y cierre de sesión

1. Abra el navegador (Chrome, Firefox, Edge o Safari) e ingrese la dirección del sistema que le dio el administrador.
2. Escriba su **correo** y su **contraseña** y pulse **Iniciar sesión**.
3. Según su rol, el sistema lo lleva a:
   * **Administrador:** *Pacientes*.
   * **Auxiliar / Recepción:** *Citas*.
   * **Odontólogo:** su **agenda** (vista semanal, con el botón **Hoy** para ver las citas del día).
4. Para salir, pulse **Cerrar sesión** en la barra superior. Hágalo siempre que se aleje del equipo.

La sesión dura 24 horas. Si el administrador desactiva su cuenta, la sesión se cierra de inmediato y no podrá volver a ingresar.

---

## 2. Roles y permisos

El sistema aplica estos permisos en el servidor: aunque alguien escriba la dirección de una pantalla a mano, no podrá ver ni modificar lo que su rol no permite.

| Tarea | Administrador | Odontólogo | Auxiliar / Recepción |
|---|:-:|:-:|:-:|
| Gestionar usuarios y horarios de atención | ✔ | | |
| Ver reportes | ✔ | | |
| Historia clínica, evoluciones, odontograma, planes y documentos | ✔ | ✔ | |
| Consultar, crear y editar pacientes | ✔ | ✔ | ✔ |
| Eliminar pacientes | ✔ | | |
| Ver la agenda y cambiar el estado de una cita | ✔ | ✔ | ✔ |
| Agendar, reprogramar y anular citas | ✔ | | ✔ |

Los menús y botones que su rol no puede usar no aparecen en pantalla.

---

## 3. Administrador

### 3.1. Usuarios del sistema
Menú **Usuarios**.

* **Crear una cuenta:** pulse **Nuevo usuario**, escriba correo, contraseña (mínimo 6 caracteres), nombre completo y rol (*Odontólogo* o *Auxiliar*). Al guardar vuelve a la lista.
* **Editar una cuenta:** pulse **Editar** en la fila del usuario. Puede cambiar nombre, correo y roles (*Administrador*, *Odontólogo*, *Auxiliar*). Para cambiar la contraseña escriba una nueva; si deja el campo vacío, se conserva la actual.
* **Desactivar una cuenta:** pulse **Desactivar** y confirme. La persona no puede ingresar y su sesión abierta deja de funcionar. Las cuentas **no se eliminan**, para conservar quién registró cada atención. Para devolver el acceso pulse **Activar**.
* El sistema no permite desactivar su propia cuenta, quitarse a sí mismo el rol de administrador, ni dejar el sistema sin ningún administrador activo.

### 3.2. Horarios de atención
Menú **Usuarios** → botón **Horario** en la fila de un odontólogo.

* Cada fila es una franja: día, hora de inicio y hora de fin. Use **+ Agregar franja** y **Quitar**, y luego **Guardar horario**.
* Si un odontólogo no tiene horario guardado, se usa el horario por defecto: lunes a viernes de 8:00 a 12:00 y de 14:00 a 18:00, sábados de 8:00 a 12:00.
* **No se pueden agendar ni reprogramar citas fuera de estas franjas.**

### 3.3. Reportes
Menú **Reportes**.

1. Elija la fecha inicial y final y genere el reporte.
2. Verá, para ese rango: citas registradas, citas **atendidas** (solo las marcadas *Atendida*), anuladas o con inasistencia, y los **ingresos por procedimientos realizados**.
3. Los ingresos son la suma de los procedimientos marcados como *Realizado* en los planes de tratamiento, con el descuento del plan aplicado. No es un registro de caja: el sistema no registra pagos.
4. Puede filtrar por tipo y estado, y descargar el detalle en CSV.

---

## 4. Auxiliar / Recepción

### 4.1. Pacientes
Menú **Pacientes**.

* **Buscar:** escriba nombre, cédula o correo en la barra de búsqueda.
* **Registrar:** pulse **Nuevo Paciente** y complete los datos. La cédula no se puede repetir.
* **Editar:** pulse **Editar** en la fila del paciente.
* Desde la fila también puede pulsar **Agendar Cita**.

### 4.2. Agendar una cita
Menú **Citas** → **+ Agendar Cita** (o haga clic en un espacio libre de la agenda semanal).

1. Seleccione el **paciente** y el **odontólogo**, la **duración** y el **motivo**.
2. Para ver los horarios libres: elija una fecha en **Consultar horas libres** y pulse **Ver disponibilidad**. Aparecen las horas en que el odontólogo atiende y no tiene otra cita; haga clic en una para elegirla.
3. Guarde. El sistema rechaza la cita, con un mensaje que explica el motivo, si:
   * la fecha ya pasó,
   * queda fuera del horario del odontólogo,
   * se cruza con otra cita del mismo odontólogo,
   * o el paciente no existe.

### 4.3. Reprogramar o anular
En **Citas** (vista lista o agenda), abra la cita y pulse **Reprogramar** o **Anular**. Al reprogramar se aplican las mismas validaciones que al agendar. Una cita anulada no se borra: queda en el historial con quién la anuló.

### 4.4. Estado de la cita
En la agenda, haga clic en la cita y use **Cambiar estado**: *Confirmada*, *En sala de espera*, *En atención*, *Atendida* o *No asistió*. Cada cambio queda registrado con el usuario y la hora.

---

## 5. Odontólogo

### 5.1. Agenda del día
Al ingresar verá su agenda. Pulse **Hoy** y **Diaria** para ver solo el día actual. Al terminar una atención, abra la cita y márquela como **Atendida** (sección 4.4).

### 5.2. Historia clínica
Menú **Historia Clínica**, seleccione el paciente. También puede pulsar **Historia Clínica** desde la lista de pacientes o desde el detalle de una cita.

* **Anamnesis:** motivo de consulta, antecedentes, medicamentos, alergias y alertas médicas. Pulse **Guardar Historia Clínica**. Medicamentos, alergias, antecedentes y alertas se guardan **cifrados**.
* **Odontograma:** actualice el estado de cada pieza con la interfaz gráfica.

### 5.3. Evoluciones
En la historia clínica, sección **Evoluciones**. Necesita que la historia esté guardada.

1. Pulse **Nueva evolución**.
2. Registre la fecha y hora de la atención, el **diagnóstico** y el **tratamiento realizado** (los dos obligatorios) y, si aplica, la descripción, las piezas, los materiales y las observaciones.
3. Pulse **Guardar evolución**. El sistema agrega su usuario automáticamente.
4. Las evoluciones se muestran de la más reciente a la más antigua y **no se pueden editar ni borrar**. Si una tiene un error, pulse **Anular**, escriba el motivo y registre una nueva. La anulada sigue visible, marcada con quién la anuló, cuándo y por qué.

### 5.4. Planes de tratamiento
En la historia clínica, **Planes de tratamiento → Ver planes**.

1. **Nuevo plan:** agregue los procedimientos (del catálogo o escritos a mano), su valor y, si aplica, un descuento. Pulse **Crear plan y presupuesto**. El plan queda en *Borrador*.
2. Cuando el paciente acepta, pulse **Paciente aceptó**.
3. Después de cada sesión, pulse **Marcar realizado** en el procedimiento. Cuando no quedan procedimientos pendientes, el plan pasa a *Finalizado*.
4. **Cancelar plan** cancela lo pendiente y conserva lo ya realizado.

### 5.5. Documentos
En la historia clínica, sección **Documentos**.

* **Subir:** elija el tipo (radiografía, consentimiento, imagen clínica, receta u otro), una descripción opcional y el archivo (PDF, JPG o PNG, máximo 10 MB). Pulse **Subir**. Los archivos se guardan cifrados.
* **Descargar** abre una copia en su equipo.
* **Anular** retira el documento de la lista indicando el motivo; no se borra del sistema.
* Antes de un procedimiento invasivo, verifique que el consentimiento informado firmado esté cargado aquí.

---

## 6. Preguntas frecuentes

**Olvidé mi contraseña.** Pida al administrador que la cambie desde *Usuarios > Editar*.

**El sistema dice "Conflicto de horario".** El odontólogo ya tiene una cita que se cruza con esa hora. Use **Ver disponibilidad** para elegir otra.

**El sistema dice que la cita queda "fuera del horario de atención".** La hora no está en las franjas del odontólogo. Elija una de las horas que muestra **Ver disponibilidad** o pida al administrador que revise el horario.

**No veo el menú Historia Clínica / Reportes / Usuarios.** Su rol no tiene ese permiso (sección 2).

**No aparece la sección Evoluciones.** Guarde primero la anamnesis de la historia clínica.

**Me equivoqué en una evolución o subí el documento equivocado.** Anúlelo indicando el motivo y registre el correcto. Por normativa, los registros clínicos no se borran.

**¿Por qué los ingresos del reporte están en cero?** Solo cuentan los procedimientos marcados *Realizado* en planes de tratamiento aceptados.

---

## 7. Solución de problemas

| Problema | Qué hacer |
|---|---|
| "Credenciales inválidas" | Revise el correo y la contraseña (distingue mayúsculas). Si persiste, pida al administrador que restablezca la contraseña. |
| "La cuenta está desactivada" | Comuníquese con el administrador. |
| La pantalla lo devuelve al inicio de sesión | La sesión venció (24 h) o su cuenta fue desactivada. Ingrese de nuevo. |
| No carga ninguna información | Verifique su conexión a internet. Si usa el servidor gratuito en la nube, la primera consulta del día puede tardar hasta un minuto mientras el servidor se activa. |
| "El archivo supera el tamaño máximo de 10 MB" | Reduzca la resolución o divida el documento. |
| "Tipo de archivo no permitido" | Convierta el archivo a PDF, JPG o PNG. |

---

## 8. Buenas prácticas y seguridad

* No comparta su usuario ni su contraseña: cada acción queda registrada a nombre de quien inició la sesión. Esto aplica a la historia clínica, las evoluciones, los documentos, los planes y los cambios de estado de las citas.
* Cierre la sesión al terminar su turno.
* Verifique la identidad del paciente (cédula) antes de registrar una evolución o subir un documento.
