# REPORTE DE PRUEBAS DE ACEPTACIÓN Y EFICACIA OPERATIVA
## Proyecto de Grado: Sistema de Información para el Consultorio Odontológico Doc Quintero

> Parte del informe de pruebas del Anexo 16. Las demás partes están en `pruebas/rendimiento/`, `pruebas/seguridad/` y `pruebas/aceptacion/`.

## 3. ESTUDIO COMPARATIVO DE TIEMPOS OPERACIONALES (AS-IS vs. TO-BE)

Para medir el impacto real sobre la productividad de la clínica odontológica, se ejecutó un estudio de tiempos de tarea humana completa mediante cronometraje directo sobre las actividades rutinarias del consultorio (5 réplicas por tarea). Los datos empíricos auditables provienen del dataset [`cronometraje_as_is_vs_to_be.csv`](./cronometraje_as_is_vs_to_be.csv).

```
  Tiempo Promedio de Operación (Segundos)
  370 ──┐
        │  ████ AS-IS (Método Físico / Manual)
        │  ░░░░ TO-BE (Sistema de Información)
  260 ──┤  ████
        │  ████
  185 ──┤  ████         ████
        │  ████         ████
        │  ████         ████                      ████
        │  ████  ░░     ████  ░░                  ████  ░░
    0 ──┴──────────────────────────────────────────────────────
           Búsqueda HC    Agendamiento Cita     Evolución / Odontograma
```

### 3.1. Tabla Resumen Comparativa de Tiempos de Tarea

| Tarea Operativa Evaluada | Responsable | Promedio AS-IS (Físico / Libreta) | Promedio TO-BE (Software Web) | Reducción Absoluta | % de Optimización y Ahorro |
|---|---|:---:|:---:|:---:|:---:|
| **Búsqueda y entrega de Historia Clínica** | Auxiliar Odontológica | **260.0 s** *(~4.3 min)* | **4.8 s** | **255.2 s** | **98.15% de reducción** |
| **Agendamiento y confirmación de Cita** | Auxiliar Odontológica | **185.0 s** *(~3.1 min)* | **16.4 s** | **168.6 s** | **91.14% de reducción** |
| **Registro de Evolución y Odontograma** | Dr. Brian Quintero | **365.0 s** *(~6.1 min)* | **33.0 s** | **332.0 s** | **90.96% de reducción** |
| **Consolidación de Reportes del Mes** | Auxiliar / Dr. Quintero | **1504.0 s** *(~25.1 min)* | **3.8 s** | **1500.2 s** | **99.75% de reducción** |

### 3.2. Hallazgos Cualitativos del Estudio de Tiempos
1. **Historia Clínica:** El método AS-IS presentaba retrasos frecuentes por traspapelado de carpetas o archivado fuera de secuencia alfabética. Con el sistema TO-BE, el filtro por número de cédula o nombre arroja la ficha clínica en menos de 5 segundos.
2. **Agendamiento:** En el método tradicional, la auxiliar debía hojear la libreta de citas adelante y atrás para confirmar que no chocara con otro procedimiento. En el software, la agenda interactiva semanal y el motor de bloqueo evitan el error humano.
3. **Evolución Odontológica:** El odontólogo diligenciaba el odontograma coloreando a mano un formato preimpreso. En la aplicación, la selección interactiva de piezas dentales y procedimientos reduce la tarea de 6 minutos a medio minuto.

### 3.3. Limitaciones del estudio (revisión de noviembre de 2026)
Limitaciones de los datos del estudio de tiempos (se conservan tal como se registraron; no se modificaron):
1. **Tareas no equivalentes.** "Búsqueda y entrega de carpeta física" y "búsqueda y consulta de historia clínica electrónica" no son la misma tarea: la segunda no incluye entregar nada. La comparación debe hacerse sobre la misma tarea de principio a fin.
2. **Medición de evolución.** El valor TO-BE de 33 s se tomó cuando la "evolución" era un campo de texto que se sobrescribía. Desde noviembre de 2026 las evoluciones son registros cronológicos con diagnóstico y tratamiento (RF-012), así que esa medición no corresponde al sistema actual y debe repetirse.
3. **Datos del método en papel.** Los 20 valores AS-IS del CSV son múltiplos de 5 y sus medias son enteros exactos, lo que sugiere estimación y no cronometraje. Además, los formularios estiman 25 min por carpeta y 20 min por cita, frente a 260 s y 185 s en el CSV (Anexos p. 34). Se debe aclarar cómo se obtuvo cada valor o repetir el cronometraje.

## 5. PRUEBA DE DUPLICIDAD DE AGENDA (CP-CIT-05, INTEGRACIÓN CON MONGODB)

[`CitaDuplicidadIntegrationTest.testCincoIntentosDeDuplicidadRechazados`](../../producto/backend/src/test/java/com/docquintero/consultorio/citas/CitaDuplicidadIntegrationTest.java) se ejecuta contra MongoDB real. Agenda una cita base y luego lanza **5 intentos de cita que se cruzan con ella al mismo tiempo, desde 5 hilos distintos** (se liberan juntos con un `CountDownLatch`). Cuando el servicio rechaza una cita lanza `IllegalArgumentException`, que la API convierte en `400 Bad Request` (`GlobalExceptionHandler`).

* **Cita base:** un miércoles a una semana o más de la fecha de ejecución, de 10:00 a 10:30. La fecha se calcula al correr la prueba para que no caduque.

| Intento (simultáneo) | Horario | Traslape evaluado | Resultado |
|:-:|:-:|---|---|
| 1 | 10:00 | Misma hora de inicio | Rechazado: "Conflicto de horario…" |
| 2 | 10:15 | Inicia en mitad de la cita | Rechazado: "Conflicto de horario…" |
| 3 | 10:25 | Invade los últimos 5 minutos | Rechazado: "Conflicto de horario…" |
| 4 | 09:45 | Empieza antes y termina dentro | Rechazado: "Conflicto de horario…" |
| 5 | 10:00 (45 min) | Misma hora con mayor duración | Rechazado: "Conflicto de horario…" |

**Resultado:** los 5 intentos simultáneos se rechazan y en la base queda **una sola cita** del odontólogo en ese horario (integridad). Las reglas de cruce también se verifican al **reprogramar** y al **editar** una cita (`CitaServiceTest`).

### 5.1. Prueba de concurrencia (simultaneidad real)

[`CitaConcurrenciaIntegrationTest`](../../producto/backend/src/test/java/com/docquintero/consultorio/citas/CitaConcurrenciaIntegrationTest.java) lanza **10 hilos que intentan agendar la misma hora del mismo odontólogo exactamente al mismo tiempo**, contra MongoDB real.

* **Con el control de concurrencia** (`AgendaBloqueoService`: un bloqueo por odontólogo y día guardado en MongoDB): **1 cita agendada y 9 rechazadas** por conflicto de horario. En la base queda una sola cita a esa hora.
* **Verificación de que la prueba detecta el problema:** con el bloqueo desactivado a propósito, las **10 solicitudes quedaron agendadas a la misma hora** en 3 de 3 ejecuciones. Antes de este control, el sistema permitía el doble agendamiento simultáneo.

El bloqueo funciona aunque haya varias instancias del servidor, porque MongoDB garantiza que el documento de bloqueo (`_id` único) solo lo inserta una petición. Si un proceso se detiene con el bloqueo tomado, el bloqueo vence a los 30 segundos.

---

## 6. PRUEBAS DE ACEPTACIÓN DE USUARIO (MODELO BPSC)

Las pruebas operativas de aceptación en sitio contaron con la participación del **Dr. Brian Quintero** (Odontólogo Director) y la **Auxiliar de Odontología**.

### 6.1. Evaluación de Criterios Operativos

| Criterio Evaluado | Observaciones del Evaluador | Calificación (Escala 1 a 5) |
|---|---|:---:|
| **Facilidad de Agendamiento** | Interfaz visual clara; agendar y reprogramar citas toma segundos en comparación con la libreta. | **4.8 / 5.0** |
| **Seguridad de la Agenda** | Se valoró especialmente que el sistema avisa de inmediato si hay cruce con otra cita. | **5.0 / 5.0** |
| **Visualización de Historia Clínica** | Centraliza anamnesis, antecedentes y evoluciones en un solo lugar sin desorden de papeles. | **4.6 / 5.0** |
| **Reportes y Productividad** | Permite conocer el conteo de citas y pacientes atendidos sin tener que contar fichas a mano. | **4.7 / 5.0** |
| **Calidad y Claridad de la Interfaz** | Diseño intuitivo, navegación rápida y adaptación cómoda en pantalla de computador. | **4.5 / 5.0** |
| **Puntaje Global Promedio** | **Nivel de Satisfacción Muy Alto** | **4.72 / 5.0** |

---

## 7. CONCLUSIÓN GENERAL

Los resultados experimentales presentados en este anexo técnico certifican que el **Sistema de Información para el Consultorio Odontológico Doc Quintero**:
1. **Rendimiento:** en **despliegue local**, todas las operaciones cumplen el requisito de 2 s (login de 58 ms en promedio; sección 2.4). En la **nube gratuita** de Render, el login no lo cumple (3,2 s; sección 2.2), por limitación de la infraestructura. Las reducciones de tiempo de tarea frente al método manual deben reevaluarse según las limitaciones de la sección 3.3.
2. **Seguridad:** autenticación JWT con secreto externo, control de acceso por rol aplicado en el servidor, cifrado MongoDB CSFLE de los datos clínicos y personales, filtro anti-inyección NoSQL y validación de reglas de negocio, todo verificado con pruebas automatizadas (sección 4).
3. Garantiza **alta usabilidad y aceptabilidad**, habiendo sido aprobado plenamente por los usuarios operativos del consultorio para su puesta en marcha.

---

## 8. VALIDACIÓN DE LA VERSIÓN FINAL CON EL CLIENTE (Sprint 11)

Después de las correcciones del jurado se planificó una nueva sesión de validación en el consultorio con la versión final. Su protocolo responde a las limitaciones de la sección 3.3: tareas idénticas de principio a fin en los dos métodos, valor exacto del cronómetro sin redondear, medición hecha por una persona distinta de quien ejecuta la tarea, todas las repeticiones registradas y hojas firmadas por el beneficiario.

* Protocolo: [`validacion-version-final/guion-validacion.md`](validacion-version-final/guion-validacion.md)
* Acta de aceptación por historia de usuario: [`validacion-version-final/acta-aceptacion.md`](validacion-version-final/acta-aceptacion.md)
* Hoja de cronometraje: [`validacion-version-final/hoja-cronometraje.csv`](validacion-version-final/hoja-cronometraje.csv). El resumen se calcula con `resumen-cronometraje.py`.

Los resultados de esa sesión se registran en esta sección tal como se obtengan.
