# Guion de la sesión de validación con el cliente (versión final)
## Sistema de Información - Consultorio Odontológico Doc Quintero

**Objetivo:** validar la versión final del sistema en el consultorio, con sus usuarios reales (Dr. Brian Quintero y la auxiliar odontológica), en dos frentes:

1. **Aceptación funcional:** cada historia de usuario (HU-001 a HU-014) se ejecuta en el sistema y el cliente firma si cumple o no (ver [`acta-aceptacion.md`](acta-aceptacion.md)).
2. **Eficacia operativa (cuarto objetivo):** se cronometran las **mismas tareas, de principio a fin**, con el método en papel y con el sistema (ver [`hoja-cronometraje.csv`](hoja-cronometraje.csv)).

Duración estimada: 1 h 30 min. Se necesita un cronómetro (el del celular sirve), el sistema desplegado en el consultorio y la agenda y las carpetas de papel actuales.

---

## Reglas para que los datos sean válidos

Estas reglas responden a lo que observó el jurado sobre el cronometraje anterior.

1. **Se registra el valor exacto del cronómetro, en segundos**, sin redondear a 5 ni a 10. Si el cronómetro marca 47 s, se anota 47.
2. **La tarea es la misma en los dos métodos**, con el mismo inicio y el mismo fin, tal como se define en la tabla de abajo. No se compara "buscar y entregar la carpeta" con "consultar en pantalla".
3. **Lo ejecuta la persona que lo hace normalmente** (auxiliar u odontólogo) y lo mide **otra persona**.
4. **Se anotan todas las repeticiones**, también las que salgan mal. Si una se interrumpe, se anota en *observaciones* y no se borra.
5. **Las mediciones con el sistema se hacen con la versión final**, la del Sprint 11 con evoluciones estructuradas y CIE-10.
6. Al terminar, el cliente revisa la hoja y la firma. La hoja original (en papel o la foto) se guarda en esta carpeta junto con el CSV.

---

## Parte A. Tareas que se cronometran (5 repeticiones por método)

| # | Proceso | Tarea (idéntica en los dos métodos) | Inicio del cronómetro | Fin del cronómetro | Ejecuta |
|---|---|---|---|---|---|
| T1 | Gestión de historia clínica | Ubicar la historia clínica de un paciente que ya vino y **tenerla disponible para el odontólogo** | El paciente da su número de documento | Papel: la carpeta está en manos del odontólogo. Sistema: la historia está abierta en la pantalla del consultorio | Auxiliar |
| T2 | Agendamiento | Asignar una cita a un paciente registrado en el primer horario libre de un día indicado | El paciente pide la cita | La cita queda anotada (papel) o guardada (sistema) y se le dice la hora al paciente | Auxiliar |
| T3 | Atención clínica | Registrar la evolución de una atención: **diagnóstico, tratamiento y observaciones** | El odontólogo termina el procedimiento | La evolución queda escrita y archivada (papel) o guardada (sistema) | Odontólogo |
| T4 | Reportes | Contar las citas de la semana anterior por estado (atendidas, canceladas, no asistió) | Se pide el dato | Se tiene el conteo completo | Auxiliar |

Use pacientes de prueba o pacientes que hayan autorizado el uso de sus datos para la prueba.

## Parte B. Aceptación por historia de usuario

Para cada HU del acta, el usuario ejecuta el escenario en el sistema, mientras uno de ustedes lee el criterio de aceptación en voz alta. El cliente marca **Cumple / No cumple** y anota sus observaciones. Si algo no cumple, se anota tal cual. Es más creíble un acta con observaciones que una perfecta.

Escenarios sugeridos (datos de prueba):
* **HU-001 / HU-002:** ingresar con usuario y contraseña; probar una contraseña errónea (mensaje genérico); cerrar sesión.
* **HU-003 / HU-004:** registrar un paciente; intentar registrar la misma identificación; buscar por número exacto y por parte del nombre.
* **HU-005 a HU-008:** en *Agendar cita*, ver la agenda del día (verde libre, rojo ocupado); agendar; intentar la misma hora (debe rechazar); reprogramar; anular; abrir *Ver citas* del paciente.
* **HU-009 a HU-011:** crear la historia (aparece el profesional responsable); intentar una segunda; registrar una evolución sin observaciones (debe pedirlas) y luego completa.
* **HU-012:** reporte de la semana: citas por estado y % de ocupación.
* **HU-013 / HU-014:** crear una cuenta, asignarle un rol, desactivarla e intentar ingresar con ella (no debe poder).

## Parte C. Después de la sesión

1. Pase la hoja de cronometraje a `hoja-cronometraje.csv`, con los mismos valores y sin cambiarlos.
2. Ejecute `python pruebas/aceptacion/validacion-version-final/resumen-cronometraje.py`. Genera `resultados-cronometraje.md` con promedios, rangos y reducción porcentual.
3. Guarde en esta carpeta el acta firmada (foto o PDF) y la foto de la hoja de cronometraje.
4. Agregue los resultados al informe [`../reporte-aceptacion.md`](../reporte-aceptacion.md), sección *Validación de la versión final*.
