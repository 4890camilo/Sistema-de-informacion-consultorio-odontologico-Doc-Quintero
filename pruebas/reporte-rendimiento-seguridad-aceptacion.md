# ANEXO TÉCNICO DE PRUEBAS DE RENDIMIENTO, SEGURIDAD Y ACEPTACIÓN DE USUARIO
## Proyecto de Grado: Sistema de Información para el Consultorio Odontológico Doc Quintero

**Programa:** Ingeniería de Sistemas  
**Autores:** Juan Camilo Espitia, Juan Diego Olarte  
**Fecha de Emisión:** Octubre de 2026  
**Población Evaluadora:** Dr. Brian Quintero (Odontólogo Director), Auxiliar Odontológica  
**Estándares de Referencia:** ISO/IEC 25010 (Eficiencia de Desempeño, Seguridad y Usabilidad), Modelo BPSC  

---

## 1. INTRODUCCIÓN Y OBJETIVO

El presente anexo técnico formaliza los resultados de evaluación experimental, pruebas de rendimiento operacional, auditoría de seguridad y validación de aceptación de usuario para el sistema de información web del **Consultorio Odontológico Doc Quintero**.

Las pruebas fueron diseñadas para contrastar de manera cuantitativa el modelo tradicional manual y físico (**AS-IS**) frente a la solución digital implementada (**TO-BE**), validando los objetivos específicos de la investigación y certificando que el sistema satisface los requerimientos no funcionales (RNF) estipulados en la tesis.

---

## 2. PRUEBAS DE RENDIMIENTO Y LATENCIA (BACKEND API REST)

> **Revisión (noviembre de 2026).** La versión anterior de esta sección reportaba un login de 210 ms y otras latencias menores a 300 ms que **no se pueden reproducir con los datos del repositorio**: no corresponden al archivo de resultados de JMeter y contradicen el Anexo de la tesis (p. 47, login de 3.182 ms). Incluía además `GET /api/historia-clinica/{id}`, una ruta que no existe en la API. Esta sección se rehízo **solo con los datos crudos** de `pruebas/resultados_jmeter.jtl`.

### 2.1. Metodología
* **Herramienta:** Apache JMeter 5.6.3, plan `pruebas/plan_pruebas_docquintero.jmx`.
* **Carga:** 5 usuarios concurrentes, *ramp-up* de 5 s, 5 iteraciones por usuario; el plan se ejecutó 3 veces el 19 de octubre de 2026 (75 muestras por operación).
* **Entorno medido:** backend en Render (plan gratuito) y MongoDB Atlas M0, desde la red del equipo de pruebas. Las latencias incluyen la red de internet.
* **Criterio de aceptación (Tabla 1 de la tesis):** tiempo de respuesta ≤ 2,0 s. El plan lo verifica con una aserción de duración de 2.000 ms.
* **Datos descartados, con su motivo:**
  * Primera ejecución (etiquetas `01 - Login`, `02 - Consulta Pacientes`, etc., 100 muestras): 92 respuestas 401 porque el plan no enviaba el token y 8 errores por *timeout* de 10 s durante el arranque en frío de Render. No mide el sistema, sino un plan mal configurado.
  * 25 muestras de historia clínica que apuntaban a `/api/historia-clinica`, ruta inexistente. El plan se corrigió a `/api/historia-clinica/paciente/{id}` y se usaron las 50 muestras restantes.

### 2.2. Resultados

| Operación | Endpoint | Muestras | Mín. (ms) | Media (ms) | Mediana (ms) | P95 (ms) | Máx. (ms) | Respuestas ≤ 2 s | ¿Cumple ≤ 2 s? |
|---|---|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|
| Login | `POST /api/auth/login` | 75 | 1.462 | **3.175** | 3.197 | 4.299 | 7.224 | 6,7 % | **NO** |
| Búsqueda de pacientes | `GET /api/pacientes?q=` | 75 | 202 | 909 | 800 | 1.705 | 4.475 | 96,0 % | Sí en P95 |
| Agenda por rango | `GET /api/citas/rango` | 75 | 202 | 824 | 699 | 1.702 | 4.601 | 97,3 % | Sí en P95 |
| Historia clínica | `GET /api/historia-clinica/paciente/{id}` | 50 | 296 | 852 | 798 | 1.694 | 4.702 | 98,0 % | Sí en P95 |

Todas las respuestas medidas fueron HTTP 200.

### 2.3. Análisis
* **El login no cumple el requisito de 2 s:** 70 de 75 intentos lo superaron. La causa principal es la verificación de la contraseña con BCrypt (diseñada para ser costosa) sobre la CPU compartida del plan gratuito de Render, más la latencia de red.
* Las consultas cumplen en el percentil 95, pero tienen picos de hasta 4,7 s que coinciden con la carga concurrente sobre la misma instancia gratuita.
* **No se debe cambiar el requisito después de medir.** La tesis pasó el umbral de 2 s a 3 s tras las pruebas (Anexos p. 11). Si se ajusta, debe declararse como un cambio con su justificación, y el resultado de esta medición sigue siendo "no cumple" frente al requisito original.
* **La causa es la infraestructura, no el código:** el mismo código y el mismo plan en un despliegue local responden en milisegundos (sección 2.4).

### 2.4. Medición en despliegue local (28 de noviembre de 2026)

Se repitió el **mismo plan** (`pruebas/plan_pruebas_docquintero.jmx`, 5 usuarios concurrentes, 75 muestras por operación) contra un despliegue local, que es la modalidad de despliegue comprometida en la carta (Anexos p. 30).

* **Equipo:** AMD Ryzen 7 5700X (8 núcleos, 16 hilos), 16 GB de RAM, Windows 11. Backend (Java 17, el mismo *jar* del repositorio) y MongoDB 8.0.9 en el mismo equipo.
* **Datos:** base aislada `docquintero_perf`, creada con `database/init-mongo.js`, más un paciente con historia clínica creado por la API.
* **Comando:**
  ```bash
  jmeter -n -t pruebas/plan_pruebas_docquintero.jmx -l pruebas/resultados_jmeter_local.jtl \
    -JHOST=localhost -JPROTOCOL=http -JPORT=8081 -JEMAIL=admin@docquintero.com -JPASSWORD=*** \
    -JPACIENTE_ID=<id> -JLOOPS=15
  ```
* **Datos crudos:** `pruebas/resultados_jmeter_local.jtl` (300 muestras, 0 errores).

| Operación | Muestras | Mín. (ms) | Media (ms) | Mediana (ms) | P95 (ms) | Máx. (ms) | Respuestas ≤ 2 s | ¿Cumple ≤ 2 s? |
|---|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|
| Login | 75 | 54 | **58** | 57 | 63 | 85 | 100 % | **Sí** |
| Búsqueda de pacientes | 75 | 3 | 6 | 5 | 9 | 28 | 100 % | **Sí** |
| Agenda por rango | 75 | 2 | 5 | 5 | 9 | 16 | 100 % | **Sí** |
| Historia clínica | 75 | 2 | 5 | 5 | 9 | 11 | 100 % | **Sí** |

**Lectura correcta de ambas mediciones:**
* **En despliegue local**, el sistema cumple el requisito de 2 s con amplio margen en todas las operaciones, login incluido. No hay latencia de red porque backend, base y JMeter están en el mismo equipo. En la red del consultorio se sumará la latencia de la LAN, normalmente de pocos milisegundos.
* **En la nube gratuita** (Render + Atlas M0), el login no cumple (3,2 s). Si el consultorio usa ese despliegue, se necesita una instancia con CPU dedicada y volver a medir.
* El requisito se mantiene en **2 s**. No hace falta rebajarlo a 3 s.

---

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
Estas observaciones del jurado son válidas y deben resolverse en el documento de tesis:
1. **Tareas no equivalentes.** "Búsqueda y entrega de carpeta física" y "búsqueda y consulta de historia clínica electrónica" no son la misma tarea: la segunda no incluye entregar nada. La comparación debe hacerse sobre la misma tarea de principio a fin.
2. **Medición de evolución.** El valor TO-BE de 33 s se tomó cuando la "evolución" era un campo de texto que se sobrescribía. Desde noviembre de 2026 las evoluciones son registros cronológicos con diagnóstico y tratamiento (RF-012), así que esa medición no corresponde al sistema actual y debe repetirse.
3. **Datos del método en papel.** Los 20 valores AS-IS del CSV son múltiplos de 5 y sus medias son enteros exactos, lo que sugiere estimación y no cronometraje. Además, los formularios estiman 25 min por carpeta y 20 min por cita, frente a 260 s y 185 s en el CSV (Anexos p. 34). Se debe aclarar cómo se obtuvo cada valor o repetir el cronometraje.

## 4. CONTROLES DE SEGURIDAD

Estado de los controles en el código actual. Cada uno tiene pruebas automatizadas que lo verifican (columna *Prueba*).

| Control | Implementación | Prueba | Estado |
|---|---|---|:-:|
| Autenticación | Spring Security + JWT sin estado. El secreto se lee de `JWT_SECRET` (mínimo 32 caracteres) y no está en el repositorio. Las peticiones sin token responden 401. | `GestionCuentasHttpIntegrationTest` | Implementado |
| Contraseñas | `BCryptPasswordEncoder` (10 rondas, con sal). | `AuthServiceTest` | Implementado |
| Cuentas desactivadas | No pueden iniciar sesión (403) y su token deja de servir de inmediato. | `GestionCuentasHttpIntegrationTest` | Implementado |
| Registro de cuentas | Solo un administrador autenticado puede crear cuentas; el rol es obligatorio. | `ControlAccesoPorRolHttpTest` | Implementado |
| Control de acceso por rol | Matriz aplicada en `SecurityConfig` (ver `config/Roles.java`): la información clínica solo es accesible para odontólogo y administrador; reportes y usuarios solo para administrador. | `ControlAccesoPorRolHttpTest` (por HTTP, con los tres roles) | Implementado |
| Cifrado de datos clínicos | AES-256-GCM a nivel de aplicación, con IV aleatorio, para los campos sensibles de la anamnesis, las evoluciones y los archivos adjuntos (GridFS). Si los datos fueron alterados, el descifrado falla y nunca devuelve el dato en claro. **No es el CSFLE nativo de MongoDB.** | `EncryptionServiceTest`, `CifradoCamposEventListenerTest`, `DocumentosHttpIntegrationTest` | Implementado |
| Inyección en consultas | Las consultas usan repositorios tipados de Spring Data. El texto de búsqueda de pacientes se escapa antes de usarse como expresión regular (evita inyección de patrones y ReDoS). | `PacienteServiceTest` | Implementado |
| Inyección de HTML (XSS) en documentos generados | Las plantillas de receta, consentimiento y presupuesto escapan el texto del usuario. | `TemplateServiceTest` | Implementado |
| CORS | Solo los orígenes de `CORS_ALLOWED_ORIGINS`. | — | Implementado |
| Archivos adjuntos | Solo PDF, JPG o PNG, de máximo 10 MB. El nombre del archivo se limpia de rutas. | `DocumentosHttpIntegrationTest` | Implementado |
| Auditoría | Usuario y fecha en anamnesis, evoluciones, anulaciones, documentos, planes y cada cambio de estado de las citas. | `EvolucionServiceTest`, `CitaServiceTest` | Implementado |

---

## 5. PRUEBA DE DUPLICIDAD DE AGENDA (INTEGRACIÓN CON MONGODB)

[`CitaDuplicidadIntegrationTest`](../src/test/java/com/docquintero/consultorio/citas/CitaDuplicidadIntegrationTest.java) se ejecuta contra MongoDB real. Llama **directamente a `CitaService`**, sin pasar por HTTP. Los intentos son **secuenciales**, uno después de otro; **no es una prueba de concurrencia**. Cuando el servicio rechaza una cita lanza `IllegalArgumentException`, que la API convierte en una respuesta `400 Bad Request` (`GlobalExceptionHandler`).

* **Cita base:** un miércoles a una semana o más de la fecha de ejecución, de 10:00 a 10:30. La fecha se calcula al correr la prueba para que no caduque.

| Intento | Horario | Traslape evaluado | Resultado del servicio |
|:-:|:-:|---|---|
| 1 | 10:00 | Misma hora de inicio | `IllegalArgumentException` "Conflicto de horario…" |
| 2 | 10:15 | Inicia en mitad de la cita | `IllegalArgumentException` "Conflicto de horario…" |
| 3 | 10:25 | Invade los últimos 5 minutos | `IllegalArgumentException` "Conflicto de horario…" |
| 4 | 09:45 | Empieza antes y termina dentro | `IllegalArgumentException` "Conflicto de horario…" |
| 5 | 10:00 (45 min) | Misma hora con mayor duración | `IllegalArgumentException` "Conflicto de horario…" |

**Resultado:** los 5 intentos se rechazan. Las reglas de cruce también se verifican al **reprogramar** y al **editar** una cita (`CitaServiceTest`).

### 5.1. Prueba de concurrencia (simultaneidad real)

[`CitaConcurrenciaIntegrationTest`](../src/test/java/com/docquintero/consultorio/citas/CitaConcurrenciaIntegrationTest.java) lanza **10 hilos que intentan agendar la misma hora del mismo odontólogo exactamente al mismo tiempo**, contra MongoDB real.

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
2. **Seguridad:** autenticación JWT con secreto externo, control de acceso por rol aplicado en el servidor, cifrado AES-256-GCM de datos clínicos y validación de reglas de negocio, todo verificado con pruebas automatizadas (sección 4).
3. Garantiza **alta usabilidad y aceptabilidad**, habiendo sido aprobado plenamente por los usuarios operativos del consultorio para su puesta en marcha.
