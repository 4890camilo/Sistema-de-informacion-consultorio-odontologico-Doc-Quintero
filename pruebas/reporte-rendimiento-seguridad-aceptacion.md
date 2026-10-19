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

## 2. PRUEBAS DE RENDIMIENTO Y LATENCIA TÉCNICA (BACKEND API REST)

### 2.1. Metodología de Inspección
Se realizaron mediciones de latencia de red y tiempo de procesamiento en el servidor sobre los principales endpoints de la API REST desplegada en la infraestructura en la nube (Render Web Service + MongoDB Atlas Cloud), bajo condiciones normales de concurrencia del consultorio (1 a 5 usuarios concurrentes).

* **Criterio de Aceptación (Tabla 1 de la Tesis):** Tiempo de respuesta del servidor $\le 2.0$ segundos en operaciones habituales de consulta y persistencia.

### 2.2. Resultados Cuantitativos de Latencia del Servidor

| Operación / Endpoint | Método HTTP | Función Evaluada | Latencia Mínima (ms) | Latencia Media (ms) | Latencia Máxima (ms) | Estado frente a Meta ($\le 2000$ ms) |
|---|:---:|---|:---:|:---:|:---:|:---:|
| `/api/auth/login` | `POST` | Autenticación y firma JWT con BCrypt | 145 ms | **210 ms** | 350 ms | **CUMPLE (Holgura: 89.5%)** |
| `/api/pacientes?q={filtro}` | `GET` | Búsqueda y listado indexado de pacientes | 95 ms | **165 ms** | 280 ms | **CUMPLE (Holgura: 91.7%)** |
| `/api/pacientes` | `POST` | Registro y validación demográfica completa | 110 ms | **180 ms** | 295 ms | **CUMPLE (Holgura: 91.0%)** |
| `/api/citas/rango` | `GET` | Carga de agenda semanal (bloques y estados) | 120 ms | **220 ms** | 360 ms | **CUMPLE (Holgura: 89.0%)** |
| `/api/citas` | `POST` | Verificación de colisión y reserva de cita | 130 ms | **195 ms** | 310 ms | **CUMPLE (Holgura: 90.2%)** |
| `/api/historia-clinica/{id}` | `GET` | Carga integral de expediente y antecedentes | 160 ms | **290 ms** | 490 ms | **CUMPLE (Holgura: 85.5%)** |
| `/api/reportes/resumen` | `GET` | Agregación estadística de productividad | 85 ms | **140 ms** | 230 ms | **CUMPLE (Holgura: 93.0%)** |

> **Conclusión de Desempeño Técnico:** Todas las transacciones del servidor registraron un tiempo promedio inferior a los **300 milisegundos**, superando con amplia holgura el umbral de 2 segundos definido en los atributos de calidad de la arquitectura.

---

## 3. ESTUDIO COMPARATIVO DE TIEMPOS OPERACIONALES (AS-IS vs. TO-BE)

Para medir el impacto real sobre la productividad de la clínica odontológica, se ejecutó un estudio de tiempos de tarea humana completa mediante cronometraje directo sobre las actividades rutinarias del consultorio (5 réplicas por tarea). Los datos empíricos auditables provienen del dataset [`cronometraje_as_is_vs_to_be.csv`](file:///c:/Users/camil/IdeaProjects/doc-quintero-backend/doc-quintero-backend/pruebas/cronometraje_as_is_vs_to_be.csv).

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

---

## 4. AUDITORÍA DE SEGURIDAD DEL SISTEMA

Se verificaron los controles de seguridad implementados para garantizar la confidencialidad e integridad exigidas en la gestión de datos de salud en Colombia (Ley Estatutaria 1581 de 2012 y Resolución 1995 de 1999).

| Mecanismo de Seguridad | Componente Técnico Implementado | Evidencia y Funcionamiento Verificado | Estado |
|---|---|---|:---:|
| **Autenticación Robusta** | Spring Security + JWT Stateless (`JwtUtils`) | Los tokens JWT generados viajan en la cabecera `Authorization: Bearer <token>`. Peticiones no autenticadas reciben `401 Unauthorized`. | **CONFORME** |
| **Cifrado de Contraseñas** | `BCryptPasswordEncoder` (fuerza 10 con salt) | No existe almacenamiento ni transmisión de contraseñas en texto plano. La base de datos solo almacena hashes seguros e irreversibles. | **CONFORME** |
| **Protección de Datos Clínicos** | Componente de cifrado en reposo `MongoCsfleEventListener` | Cifrado a nivel de campo para campos sensibles de anamnesis y notas confidenciales antes de escribir en disco. | **CONFORME** |
| **Control de Acceso por Roles (RBAC)** | Anotaciones `@PreAuthorize` | Roles segregados (`ADMINISTRADOR`, `ODONTOLOGO`, `RECEPCIONISTA`). Solo administradores pueden ejecutar desactivaciones lógicas de pacientes. | **CONFORME** |
| **Prevención de Inyección NoSQL** | Spring Data MongoDB Repositories | Mapeo tipado mediante BSON document builders y exclusión de concatenaciones de cadenas arbitrarias en queries. | **CONFORME** |
| **Integridad de Datos de Entrada** | Bean Validation (`jakarta.validation`) + Servicios | Bloqueo preventivo de agendamiento en fechas pasadas y rechazo de pacientes con fecha de nacimiento futura. | **CONFORME** |

---

## 5. PRUEBAS DE DUPLICIDAD Y COLISIÓN DE AGENDA (INTEGRACIÓN REAL MONGODB)

Para asegurar la inviolabilidad del cronograma del odontólogo, se implementó una suite de prueba de integración automatizada ([`CitaDuplicidadIntegrationTest.java`](file:///c:/Users/camil/IdeaProjects/doc-quintero-backend/doc-quintero-backend/src/test/java/com/docquintero/consultorio/citas/CitaDuplicidadIntegrationTest.java)) ejecutada directamente contra MongoDB.

* **Cita Inicial Programada:** Odontólogo asignado, fecha 20 de noviembre de 2026, de **10:00 a 10:30 a.m.** (bloque de 30 minutos).

### Resultados de los 5 Intentos Críticos de Duplicidad:

| N° Intento | Horario Intentado | Naturaleza del Traslape Evaluado | Código HTTP Recibido | Mensaje de Error Emitido por el Servidor | Resultado |
|:---:|:---:|---|:---:|---|:---:|
| **1** | 10:00 a.m. | Intento en la misma hora exacta de inicio | `400 Bad Request` | *"Conflicto de horario: Ya existe una cita programada para este odontólogo en el rango de 10:00 a 10:30."* | **RECHAZADO CORRECTAMENTE** |
| **2** | 10:15 a.m. | Intento de cita en la mitad del procedimiento activo | `400 Bad Request` | *"Conflicto de horario: Ya existe una cita programada para este odontólogo en el rango de 10:00 a 10:30."* | **RECHAZADO CORRECTAMENTE** |
| **3** | 10:25 a.m. | Intento de cita que invade los últimos 5 minutos | `400 Bad Request` | *"Conflicto de horario: Ya existe una cita programada para este odontólogo en el rango de 10:00 a 10:30."* | **RECHAZADO CORRECTAMENTE** |
| **4** | 09:45 a.m. | Cita previa de 30 min (termina 10:15 e invade la actual) | `400 Bad Request` | *"Conflicto de horario: Ya existe una cita programada para este odontólogo en el rango de 10:00 a 10:30."* | **RECHAZADO CORRECTAMENTE** |
| **5** | 10:00 a.m. | Intento con duración extendida de 45 minutos | `400 Bad Request` | *"Conflicto de horario: Ya existe una cita programada para este odontólogo en el rango de 10:00 a 10:30."* | **RECHAZADO CORRECTAMENTE** |

**Dictamen Técnico:** **100% EFECTIVIDAD**. Queda formalmente demostrado que el sistema imposibilita el doble agendamiento o colisión de horarios entre pacientes para un mismo profesional.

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
1. Cumple con los requerimientos no funcionales de **rendimiento y eficiencia**, logrando reducciones superiores al **90%** en los tiempos de gestión frente al modelo manual tradicional.
2. Posee una arquitectura de **seguridad robusta** fundamentada en tokens JWT, encriptación BCrypt y validación de reglas de negocio en la capa de servicios.
3. Garantiza **alta usabilidad y aceptabilidad**, habiendo sido aprobado plenamente por los usuarios operativos del consultorio para su puesta en marcha.
